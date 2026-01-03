package com.lj.iot.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lj.iot.config.DevProperties;
import com.lj.iot.dao.entity.Device;
import com.lj.iot.dao.entity.HotelUserAccount;
import com.lj.iot.dao.entity.UserAccount;
import com.lj.iot.dao.entity.UserDevice;
import com.lj.iot.dao.mapper.*;
import com.lj.iot.enums.AppIdEnum;
import com.lj.iot.mqtt.MqttSend;
import com.lj.iot.mqtt.MqttSub;
import com.lj.iot.mqtt.dto.ThingModelDto;
import com.lj.iot.mqtt.dto.ThingModelPropertyDto;
import com.lj.iot.service.UpgradeService;
import com.lj.iot.util.LjUtils;
import com.lj.iot.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author ykl
 * @since 2024/1/23
 */
@RestController
@Slf4j
@Api(tags = "设备监控相关接口")
public class DeviceTestController {

    @Resource
    private MqttSub mqttSub;
    @Resource
    private MqttSend mqttSend;
    @Resource
    private DevProperties devProperties;
    @Resource
    private UpgradeService upgradeService;
    @Resource
    private Device4FriendMapper device4FriendMapper;
    @Resource
    private DeviceHotelWechatMapper deviceHotelWechatMapper;
    @Resource
    private UserDevice4FriendMapper userDevice4FriendMapper;
    @Resource
    private UserDeviceHotelWechatMapper userDeviceHotelWechatMapper;
    @Resource
    private UserAccountHotelWechatMapper userAccountHotelWechatMapper;
    @Resource
    private UserAccount4FriendMapper userAccount4FriendMapper;
    @Resource
    private HotelUserAccountHotelWechatMapper hotelUserAccountHotelWechatMapper;
    @Resource
    private HotelUserAccount4FriendMapper hotelUserAccount4FriendMapper;

    private ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private String appId;
    private String deviceId;
    private UpgradeCmdVo upgradeCmdVo;

    @GetMapping("/mqtt/client/open/test/device/getAppList")
    @ApiOperation("获取当前监控的升级指令信息")
    public CommonResultVo<List<AppVo>> getAppList() {
        return CommonResultVo.SUCCESS(devProperties.getAppList());
    }

    @GetMapping("/mqtt/client/open/test/device/getCurrentUpgradeCmdInfo")
    @ApiOperation("获取当前监控的升级指令信息")
    public CommonResultVo<UpgradeCmdVo> getCurrentUpgradeCmdInfo() {
        return CommonResultVo.SUCCESS(upgradeCmdVo);
    }

    @GetMapping("/mqtt/client/open/test/device/getCurrentAppId")
    @ApiOperation("获取当前监控环境")
    public CommonResultVo<String> getCurrentAppId() {
        return CommonResultVo.SUCCESS(this.appId);
    }

    @GetMapping("/mqtt/client/open/test/device/getCurrentDeviceId")
    @ApiOperation("获取当前监控设备Id")
    public CommonResultVo<String> getCurrentDeviceId() {
        return CommonResultVo.SUCCESS(this.deviceId);
    }

    @GetMapping("/mqtt/client/open/test/device/monitor")
    @ApiOperation("开始监控设备")
    public CommonResultVo monitor(@RequestParam String appId, @RequestParam String deviceId) {

        if (AppIdEnum.isInValid(appId)) {
            return CommonResultVo.FAILURE_MSG("appId错误,有效appId: " + JSONObject.toJSONString(AppIdEnum.allSet()));
        }
        Device device = getDeviceByAppId(appId, deviceId);
        if (device == null) {
            return CommonResultVo.FAILURE_MSG("设备未入库! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }
        UserDevice userDevice = getUserDeviceByAppId(appId, deviceId);
        log.info("userDevice ={}", userDevice);

        mqttSub.setMonitorDevice(appId, device.getProductId(), deviceId);
        this.appId = appId;
        this.deviceId = deviceId;
        upgradeService.clearWaitList();

        return CommonResultVo.SUCCESS();
    }

    @GetMapping("/mqtt/client/open/test/device/reboot")
    @ApiOperation("设备重启")
    public CommonResultVo reboot(@RequestParam String deviceId) {
        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }
        Device device = getDeviceByAppId(appId, deviceId);
        if (device == null) {
            return CommonResultVo.FAILURE_MSG("设备未入库! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }
        mqttSend.reboot(device.getProductId(), deviceId);
        return CommonResultVo.SUCCESS();
    }

    @GetMapping("/mqtt/client/open/test/device/unbind")
    @ApiOperation("解绑设备")
    public CommonResultVo unbind(@RequestParam String deviceId) {

        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }

        Device device = getDeviceByAppId(appId, deviceId);
        if (device == null) {
            return CommonResultVo.FAILURE_MSG("设备未入库! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }

        UserDevice userDevice = getUserDeviceByAppId(appId, deviceId);
        if (userDevice == null) {
            return CommonResultVo.FAILURE_MSG("设备已解绑,无需重复解绑! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }
        List<UserDevice> subDeviceList = getSubDeviceList(appId, deviceId, false);
        if (CollectionUtil.isNotEmpty(subDeviceList)) {
            subDeviceList.forEach(x -> {
                executor.schedule(() -> {
                    log.info("unbind subDeviceList={} {} {}", x.getCustomName(), x.getProductId(), x.getDeviceId());
                    mqttSend.sendTopologyDelete(userDevice.getProductId(), userDevice.getDeviceId(), x.getProductId(), x.getDeviceId());
                }, 1, TimeUnit.SECONDS);
            });
        }
        //最后给主控自身发一个
        executor.schedule(() -> {
            log.info("unbind master device={} {} {}", userDevice.getCustomName(), userDevice.getProductId(), userDevice.getDeviceId());
            mqttSend.sendTopologyDelete(userDevice.getProductId(), userDevice.getDeviceId(), userDevice.getProductId(), userDevice.getDeviceId());
        }, 1, TimeUnit.SECONDS);

        unbindDeviceByAppId(appId, deviceId);

        return CommonResultVo.SUCCESS();
    }


    @GetMapping("/mqtt/client/open/test/device/lockOrUnlockMaster")
    @ApiOperation("解锁or锁定主控")
    public CommonResultVo lockOrUnlockMaster(@RequestParam String deviceId, @RequestParam Integer flag) {

        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }
        Device device = getDeviceByAppId(appId, deviceId);
        if (device == null) {
            return CommonResultVo.FAILURE_MSG("设备未入库! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }
        setUserDeviceByAppId(this.appId, deviceId, flag);
        mqttSend.sendLockOrUnlockMaster(device.getProductId(), deviceId, flag);
        return CommonResultVo.SUCCESS();
    }

    @GetMapping("/mqtt/client/open/test/device/controlMasterSwitch")
    @ApiOperation("主控开关指令下发")
    public CommonResultVo controlMasterSwitch(@RequestParam String deviceId, @RequestParam Integer open) {

        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }
        Device device = getDeviceByAppId(appId, deviceId);
        if (device == null) {
            return CommonResultVo.FAILURE_MSG("设备未入库! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }

        UserDevice userDevice = getOneMasterSwitchDeviceByAppId(appId, deviceId);
        if (userDevice == null) {
            //解绑情形直接发,默认控第一个开关
            mqttSend.controlMasterSwitch(device.getProductId(), deviceId, getControlThingModel(null, open));
        } else {
            ThingModelDto sendThing = getControlThingModel(userDevice.getThingModel(), open);
            mqttSend.controlMasterSwitch(device.getProductId(), deviceId, sendThing);
            //因为没有消息id，无法知道是不是自己下发的控制,先直接更新用户设备属性
            setUserDeviceThingModelByAppId(appId, deviceId, sendThing);
        }
        return CommonResultVo.SUCCESS();
    }

    private ThingModelDto getControlThingModel(String thingModelStr, Integer open) {
        try {
            ThingModelDto thingModel = null;
            if (StringUtils.isBlank(thingModelStr)) {
                List<ThingModelPropertyDto> sendProperty = new ArrayList<>();
                sendProperty.add(ThingModelPropertyDto.builder()
                        .identifier("powerstate_1")
                        .value(open)
                        .build());
                thingModel = ThingModelDto.builder()
                        .properties(sendProperty)
                        .build();
                return thingModel;
            }
            thingModel = JSONObject.parseObject(thingModelStr, ThingModelDto.class);
            if (CollectionUtils.isEmpty(thingModel.getProperties())) {
                throw new CommonException(-1, "设备物模型错误!thingModelStr=" + thingModelStr);
            }
            ThingModelDto sendThing = new ThingModelDto();
            List<ThingModelPropertyDto> sendProperty = new ArrayList<>();
            sendProperty.add(thingModel.getProperties().get(0));
            sendProperty.get(0).setValue(open);
            sendThing.setProperties(sendProperty);
            return sendThing;
        } catch (Exception e) {
            throw new CommonException(-1, "设备物模型解析错误!thingModelStr=" + thingModelStr);
        }
    }


    @GetMapping("/mqtt/client/open/test/device/info")
    @ApiOperation("设备详情")
    public CommonResultVo info(@RequestParam String deviceId) {

        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }

        Device device = getDeviceByAppId(appId, deviceId);
        if (device == null) {
            return CommonResultVo.FAILURE_MSG("设备未入库! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }
        UserDevice userDevice = getUserDeviceByAppId(appId, deviceId);
        if (userDevice != null) {
            device.setBindUserMobile(getMobileByUserId(appId, userDevice.getUserId()));
        }
        device.setUserDevice(userDevice);
        return CommonResultVo.SUCCESS(device);
    }

    @GetMapping("/mqtt/client/open/test/device/subDeviceList")
    @ApiOperation("子设备列表")
    public CommonResultVo<List<SimpleUserDeviceVo>> subDeviceList(@RequestParam String deviceId) {

        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }
        UserDevice userDevice = getUserDeviceByAppId(appId, deviceId);
        if (userDevice == null) {
            return CommonResultVo.FAILURE_MSG("设备已解绑! appId=[" + appId + "] deviceId=[" + deviceId + "]");
        }
        List<UserDevice> subList = getSubDeviceList(appId, deviceId, true);
        if (CollectionUtil.isEmpty(subList)) {
            return CommonResultVo.SUCCESS(new ArrayList<>());
        }
        List<SimpleUserDeviceVo> retList = subList.stream().map(x -> {
            ThingModelDto thingModelDto = null;
            if (StringUtils.isNotBlank(x.getThingModel())) {
                thingModelDto = JSONObject.parseObject(x.getThingModel(), ThingModelDto.class);
            }
            return SimpleUserDeviceVo.builder()
                    .productId(x.getProductId())
                    .deviceId(x.getDeviceId())
                    .customName(x.getCustomName())
                    .deviceName(x.getDeviceName())
                    .homeId(x.getHomeId())
                    .userId(x.getUserId())
                    .status(x.getStatus())
                    .openStatus((thingModelDto != null && CollectionUtils.isNotEmpty(thingModelDto.getProperties()))
                            && Integer.parseInt(thingModelDto.getProperties().get(0).getValue().toString()) == 1)
                    .build();
        }).collect(Collectors.toList());
        return CommonResultVo.SUCCESS(retList);
    }

    @GetMapping("/mqtt/client/open/test/device/latestMqttMsg")
    @ApiOperation("最近mqtt交互消息")
    public CommonResultVo<List<MqttMessageVo>> latestMqttMsg() {
        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }
        return CommonResultVo.SUCCESS(mqttSub.latestMqttMsg());
    }

    @GetMapping("/mqtt/client/open/test/device/latestMqttMsgPage")
    @ApiOperation("最近mqtt交互消息")
    public CommonResultVo<PagingVo<MqttMessageVo>> latestMqttMsgPage(@RequestParam(required = false, defaultValue = "1") Integer pageNum,
                                                                     @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        if (StringUtils.isBlank(appId)) {
            return CommonResultVo.FAILURE_MSG("请先调用monitor接口设置对应appId!");
        }
        List<MqttMessageVo> list = mqttSub.latestMqttMsg();
        if (CollectionUtils.isEmpty(list)) {
            return CommonResultVo.SUCCESS(new PagingVo<>(pageNum, pageSize, 0, list));
        }
        List<MqttMessageVo> pageList = new ArrayList<>();
        for (int i = (pageNum - 1) * pageSize; i < pageNum * pageSize && i < list.size(); i++) {
            pageList.add(list.get(i));
        }
        return CommonResultVo.SUCCESS(new PagingVo<>(pageNum, pageSize, list.size(), pageList));
    }

    @GetMapping("/mqtt/client/open/test/device/sendUpgrade")
    @ApiOperation("给指定设备发送升级指令(如果设备不在线会等待设备上线后发送)")
    public CommonResultVo sendUpgrade(@RequestParam String appId, @RequestParam String deviceIds, @RequestParam String url,
                                      @RequestParam String hardwareVersion,
                                      @RequestParam String softwareVersion) {

        deviceIds = deviceIds.replaceAll(" ", "");
        appId = appId.replaceAll(" ", "");
        hardwareVersion = hardwareVersion.replaceAll(" ", "");
        softwareVersion = softwareVersion.replaceAll(" ", "");
        String[] deviceIdArr = deviceIds.split(",");
        if (deviceIdArr.length <= 0) {
            return CommonResultVo.FAILURE_MSG("参数错误,deviceIds=" + deviceIds);
        }
        if (AppIdEnum.isInValid(appId)) {
            return CommonResultVo.FAILURE_MSG("appId错误,有效appId: " + JSONObject.toJSONString(AppIdEnum.allSet()));
        }
        if (!appId.equals(this.appId)) {
            //切换环境了，原来监控的单个设备就无效了
            this.deviceId = deviceIdArr[0];
            mqttSub.setMonitorDevice(appId, devProperties.getMasterProductId(), this.deviceId);
        }
        this.appId = appId;
        upgradeService.clearWaitList();

        upgradeCmdVo = UpgradeCmdVo.builder()
                .sendUpgradeDeviceIds(deviceIds)
                .url(url)
                .hardwareVersion(hardwareVersion)
                .softwareVersion(softwareVersion)
                .build();

        List<String> deviceIdList = LjUtils.arrToList(deviceIdArr);
        List<String> retList = getValidDeviceIdList(appId, deviceIdList);
        deviceIdList.removeIf(retList::contains);

        if (retList.size() != deviceIdArr.length) {
            return CommonResultVo.FAILURE_MSG("参数错误,无效设备id列表:" + deviceIdList);
        }

        for (String deviceId : deviceIdArr) {
            upgradeService.waitOnlineSendUpgrade(deviceId, url, hardwareVersion, softwareVersion);
        }
        return CommonResultVo.SUCCESS();
    }

    @GetMapping("/mqtt/client/open/test/device/checkUpgradeRet")
    @ApiOperation("检查指定设备ID列表升级成功状态")
    public CommonResultVo<UpgradeCheckRetVo> checkUpgradeRet() {

        if (upgradeCmdVo == null) {
            return CommonResultVo.FAILURE_MSG("请先调用sendUpgrade接口下发需要升级的设备列表!");
        }

        List<String> deviceIdList = LjUtils.arrToList(upgradeCmdVo.getSendUpgradeDeviceIds().split(","));
        List<String> successList = getUpgradeSuccessDeviceIdList(appId, deviceIdList, upgradeCmdVo.getSoftwareVersion());
        deviceIdList.removeIf(successList::contains);

        return CommonResultVo.SUCCESS(UpgradeCheckRetVo.builder()
                .allList(LjUtils.arrToList(upgradeCmdVo.getSendUpgradeDeviceIds().split(",")))
                .successList(successList)
                .failedList(deviceIdList)
                .waitSendUpgradeList(upgradeService.getWaitUpgradeList())
                .failedOfflineDeviceList(getFailedOfflineDeviceList(appId, deviceIdList))
                .build());
    }

    private List<String> getFailedOfflineDeviceList(String appId, List<String> deviceIdList) {

        if (CollectionUtil.isEmpty(deviceIdList)) {
            return new ArrayList<>();
        }

        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            return userDevice4FriendMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId, deviceIdList)
                    .eq(UserDevice::getStatus, false)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            return userDeviceHotelWechatMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId, deviceIdList)
                    .eq(UserDevice::getStatus, false)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    private List<String> getUpgradeSuccessDeviceIdList(String appId, List<String> deviceIdList, String version) {

        if (CollectionUtil.isEmpty(deviceIdList)) {
            return new ArrayList<>();
        }
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            return userDevice4FriendMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId, deviceIdList)
                    .eq(UserDevice::getSoftWareVersion, version)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            return userDeviceHotelWechatMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId, deviceIdList)
                    .eq(UserDevice::getSoftWareVersion, version)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    //获取有效的设备id列表
    private List<String> getValidDeviceIdList(String appId, List<String> deviceIdList) {

        if (CollectionUtil.isEmpty(deviceIdList)) {
            return new ArrayList<>();
        }
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            return userDevice4FriendMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId, deviceIdList)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            return userDeviceHotelWechatMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId, deviceIdList)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }


    private Device getDeviceByAppId(String appId, String deviceId) {

        Device ret;
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            ret = device4FriendMapper.selectById(deviceId);
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            ret = deviceHotelWechatMapper.selectById(deviceId);
        } else {
            return null;
        }
        if (ret != null && !devProperties.getMasterProductId().equals(ret.getProductId())) {
            throw new CommonException(-1, "非主控设备!productId=" + ret.getProductId());
        }
        return ret;
    }

    private UserDevice getUserDeviceByAppId(String appId, String deviceId) {

        UserDevice ret;
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            ret = userDevice4FriendMapper.selectById(deviceId);
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            ret = userDeviceHotelWechatMapper.selectById(deviceId);
        } else {
            return null;
        }
        if (ret != null && !devProperties.getMasterProductId().equals(ret.getProductId())) {
            throw new CommonException(-1, "非主控设备!productId=" + ret.getProductId());
        }
        return ret;
    }

    //获取主控虚设备,多个开关，获取一个就行
    private UserDevice getOneMasterSwitchDeviceByAppId(String appId, String deviceId) {

        UserDevice ret;
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            ret = userDevice4FriendMapper.selectOne(new LambdaUpdateWrapper<UserDevice>()
                    .eq(UserDevice::getMasterDeviceId, deviceId)
                    .eq(UserDevice::getSignalType, "INVENTED")
                    .last("limit 1")
            );
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            ret = userDeviceHotelWechatMapper.selectOne(new LambdaUpdateWrapper<UserDevice>()
                    .eq(UserDevice::getMasterDeviceId, deviceId)
                    .eq(UserDevice::getSignalType, "INVENTED")
                    .last("limit 1")
            );
        } else {
            return null;
        }
        if (ret != null && !devProperties.getMasterProductId().equals(ret.getProductId())) {
            throw new CommonException(-1, "非主控设备!productId=" + ret.getProductId());
        }
        return ret;
    }

    private void setUserDeviceByAppId(String appId, String deviceId, Integer flag) {

        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            userDevice4FriendMapper.update(null, new LambdaUpdateWrapper<UserDevice>()
                    .eq(UserDevice::getDeviceId, deviceId)
                    .set(UserDevice::getIsDel, flag == 1)
            );
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            userDeviceHotelWechatMapper.update(null, new LambdaUpdateWrapper<UserDevice>()
                    .eq(UserDevice::getDeviceId, deviceId)
                    .set(UserDevice::getIsDel, flag == 1)
            );
        }
    }

    private void setUserDeviceThingModelByAppId(String appId, String deviceId, ThingModelDto thingModelDto) {

        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            userDevice4FriendMapper.update(null, new LambdaUpdateWrapper<UserDevice>()
                    .eq(UserDevice::getDeviceId, deviceId)
                    .set(UserDevice::getThingModel, JSONObject.toJSONString(thingModelDto))
            );
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            userDeviceHotelWechatMapper.update(null, new LambdaUpdateWrapper<UserDevice>()
                    .eq(UserDevice::getDeviceId, deviceId)
                    .set(UserDevice::getThingModel, JSONObject.toJSONString(thingModelDto))
            );
        }
    }

    private UserDevice getSubDevice(String appId, String subDeviceId) {
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            return userDevice4FriendMapper.selectOne(new LambdaQueryWrapper<UserDevice>()
                    .eq(UserDevice::getDeviceId, subDeviceId)
                    .eq(UserDevice::getMasterDeviceId, deviceId)
            );
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {

            return userDeviceHotelWechatMapper.selectOne(new LambdaQueryWrapper<UserDevice>()
                    .eq(UserDevice::getDeviceId, subDeviceId)
                    .eq(UserDevice::getMasterDeviceId, deviceId)
            );
        }
        return null;
    }

    //获取需要发送拓扑关系删除消息的子设备列表 includeInventedDevice: 是否包含虚设备
    private List<UserDevice> getSubDeviceList(String appId, String deviceId, boolean includeInventedDevice) {

        List<UserDevice> retList = null;

        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {

            retList = userDevice4FriendMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .ne(UserDevice::getDeviceId, deviceId)//排除自身，最后给主控发拓扑删除命令
                    .eq(UserDevice::getMasterDeviceId, deviceId)
                    .ne(!includeInventedDevice, UserDevice::getSignalType, "INVENTED")//排除虚设备
            );
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {

            retList = userDeviceHotelWechatMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .ne(UserDevice::getDeviceId, deviceId)//排除自身，最后给主控发拓扑删除命令
                    .eq(UserDevice::getMasterDeviceId, deviceId)
                    .ne(!includeInventedDevice, UserDevice::getSignalType, "INVENTED")//排除虚设备
            );
        }
        return retList;
    }

    private void unbindDeviceByAppId(String appId, String deviceId) {

        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            userDevice4FriendMapper.delete(new LambdaQueryWrapper<UserDevice>().eq(UserDevice::getMasterDeviceId, deviceId));
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            userDeviceHotelWechatMapper.delete(new LambdaQueryWrapper<UserDevice>().eq(UserDevice::getMasterDeviceId, deviceId));
        }
    }

    private String getMobileByUserId(String appId, String userId) {
        if (StringUtils.isBlank(userId)) {
            return "";
        }
        if (appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())) {
            UserAccount userAccount = userAccount4FriendMapper.selectById(userId);
            if (userAccount != null) {
                return userAccount.getMobile();
            }
            HotelUserAccount hotelUserAccount = hotelUserAccount4FriendMapper.selectById(userId);
            if (hotelUserAccount != null) {
                return hotelUserAccount.getMobile();
            }
        } else if (appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())) {
            UserAccount userAccount = userAccountHotelWechatMapper.selectById(userId);
            if (userAccount != null) {
                return userAccount.getMobile();
            }
            HotelUserAccount hotelUserAccount = hotelUserAccountHotelWechatMapper.selectById(userId);
            if (hotelUserAccount != null) {
                return hotelUserAccount.getMobile();
            }
        }
        return "";
    }

}
