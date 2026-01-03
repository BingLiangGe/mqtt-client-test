package com.lj.iot.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lj.iot.config.DevProperties;
import com.lj.iot.dao.entity.UserDevice;
import com.lj.iot.dao.mapper.UserDevice4FriendMapper;
import com.lj.iot.dao.mapper.UserDeviceHotelWechatMapper;
import com.lj.iot.enums.AppIdEnum;
import com.lj.iot.mqtt.MqttSend;
import com.lj.iot.mqtt.MqttSub;
import com.lj.iot.vo.UpgradeVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author ykl
 * @since 2024/1/24
 */
@Service
@Slf4j
public class UpgradeService {

    @Resource
    private DevProperties devProperties;
    @Resource
    private ExecutorService executorService;
    @Resource
    private MqttSend mqttSend;
    @Resource
    private MqttSub mqttSub;
    @Resource
    private UserDevice4FriendMapper userDevice4FriendMapper;
    @Resource
    private UserDeviceHotelWechatMapper userDeviceHotelWechatMapper;

    //等待升级的设备列表
    private ConcurrentHashMap<String, UpgradeVo> waitUpgradeDeviceMap = new ConcurrentHashMap<>();

    //切换环境，要清空等待列表
    public void clearWaitList(){
        waitUpgradeDeviceMap.clear();
    }

    public List<String> getWaitUpgradeList(){
        if(waitUpgradeDeviceMap.isEmpty()){
            return new ArrayList<>();
        }
        List<String> deviceIdList = new ArrayList<>();
        waitUpgradeDeviceMap.forEach((k,v)->{
            deviceIdList.add(k);
        });
        return deviceIdList;
    }

    //等待设备上线后发送升级指令
    public void waitOnlineSendUpgrade( String deviceId,  String url, String hardwareVersion, String softwareVersion){

        if(StringUtils.isBlank(deviceId)){
            return;
        }
        waitUpgradeDeviceMap.put(deviceId, UpgradeVo.builder()
                .url(url)
                .hardwareVersion(hardwareVersion)
                .softwareVersion(softwareVersion)
                .build());
        checkOnlineSendUpgrade();
    }

    //检查userDevice表的status判断是否在线，在线再发升级指令
    @Scheduled(fixedRate = 60,timeUnit = TimeUnit.SECONDS)
    public void checkOnlineSendUpgrade(){

        if(waitUpgradeDeviceMap.isEmpty()){
            return;
        }
        List<String> deviceIdList = new ArrayList<>();
        waitUpgradeDeviceMap.forEach((k,v)->{
            deviceIdList.add(k);
        });

        log.info("checkOnlineSendUpgrade deviceIdList={}",deviceIdList);

        List<String> onlineDeviceIdList = getOnlineDeviceList(mqttSub.getAppId(),deviceIdList);
        if(CollectionUtil.isEmpty(onlineDeviceIdList)){
            return;
        }

        onlineDeviceIdList.forEach(x->{
            executorService.submit(()->{
                UpgradeVo upgradeVo = waitUpgradeDeviceMap.get(x);
                if(upgradeVo == null){
                    return;
                }
                mqttSend.sendUpgrade(devProperties.getMasterProductId(),x,upgradeVo.getUrl(),upgradeVo.getHardwareVersion(),upgradeVo.getSoftwareVersion());
                waitUpgradeDeviceMap.remove(x);
            });
        });

    }

    private List<String> getOnlineDeviceList(String appId, List<String> deviceIdList){

        if(CollectionUtil.isEmpty(deviceIdList)){
            return new ArrayList<>();
        }
        if(appId.equals(AppIdEnum.FOUR_FRIEND.getAppId())){
            return userDevice4FriendMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId,deviceIdList)
                    .eq(UserDevice::getStatus,true)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        }else if(appId.equals(AppIdEnum.HOTEL_WECHAT.getAppId()) || appId.equals(AppIdEnum.HOTEL_APP.getAppId())){
            return userDeviceHotelWechatMapper.selectList(new LambdaQueryWrapper<UserDevice>()
                    .in(UserDevice::getDeviceId,deviceIdList)
                    .eq(UserDevice::getStatus,true)
            ).stream().map(UserDevice::getDeviceId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
