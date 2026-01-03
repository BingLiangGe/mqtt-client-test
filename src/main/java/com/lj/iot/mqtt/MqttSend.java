package com.lj.iot.mqtt;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.lj.iot.mqtt.client.LjMqttClient;
import com.lj.iot.mqtt.dto.MqttParamDto;
import com.lj.iot.mqtt.dto.ThingModelDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author ykl
 * @since 2024/1/23
 */
@Component
@Slf4j
public class MqttSend {

    @Resource
    private LjMqttClient ljMqttClient;

    public void reboot(String productId,String deviceId){

        //只能重启主控
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("productId", productId);
        jsonObject.put("deviceId", deviceId);
        String topic = String.format("sys/%s/%s/thing/service/device/restart", productId, deviceId);
        MqttParamDto paramDto = MqttParamDto.builder()
                .id(IdUtil.simpleUUID())
                .time(DateUtil.current())
                .data(jsonObject)
                .build();
        ljMqttClient.publish(topic,JSONObject.toJSONString(paramDto),1);
    }

    //给主控下发 拓扑关系变化-删除子设备 的消息
    public void sendTopologyDelete(String masterProductId,String masterDeviceId,String productId,String deviceId){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("productId", productId);
        jsonObject.put("deviceId", deviceId);
        String topic = String.format("sys/%s/%s/thing/service/topology/delete", masterProductId, masterDeviceId);

        // 旗云酒店-时间固定 ????
//        if ("1.3".equals(userDevice.getHardWareVersion())) {
//            paramDto = MqttParamDto.builder()
//                    .id(IdUtil.simpleUUID())
//                    .time(1693917705000L)
//                    .data(jsonObject)
//                    .build();
//        }

        MqttParamDto paramDto = MqttParamDto.builder()
                .id(IdUtil.simpleUUID())
                .time(DateUtil.current())
                .data(jsonObject)
                .build();
        ljMqttClient.publish(topic,JSONObject.toJSONString(paramDto),1);
    }

    public void sendUpgrade(String productId, String deviceId, String url,String hardwareVersion, String softwareVersion){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("productId", productId);
        jsonObject.put("deviceId", deviceId);
        jsonObject.put("hardwareversion", hardwareVersion);
        jsonObject.put("filepath", url);
        jsonObject.put("softwareversion", softwareVersion);
        jsonObject.put("time", DateUtil.current());
        String topic = String.format("sys/%s/%s/thing/service/topology/ota", productId, deviceId);
        ljMqttClient.publish(topic,JSONObject.toJSONString(jsonObject),1);
    }

    //flag: 0-unlock 1-lock
    public void sendLockOrUnlockMaster(String productId, String deviceId,Integer flag){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", deviceId);
        jsonObject.put("enable", flag);
        String topic = String.format("sys/%s/%s/thing/service/trigger/clock", productId, deviceId);
        MqttParamDto paramDto = MqttParamDto.builder()
                .id(IdUtil.simpleUUID())
                .time(DateUtil.current())
                .data(jsonObject)
                .build();
        ljMqttClient.publish(topic,JSONObject.toJSONString(paramDto),1);
    }

    public void controlMasterSwitch(String productId, String deviceId, ThingModelDto sendThing){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("productId", productId);
        jsonObject.put("deviceId", deviceId);
        jsonObject.put("properties", sendThing.simpleProperties());

        String topic = String.format("sys/%s/%s/thing/service/property/set", productId, deviceId);
        MqttParamDto paramDto = MqttParamDto.builder()
                .id(IdUtil.simpleUUID())
                .time(DateUtil.current())
                .data(jsonObject)
                .build();
        ljMqttClient.publish(topic,JSONObject.toJSONString(paramDto),1);
    }

}
