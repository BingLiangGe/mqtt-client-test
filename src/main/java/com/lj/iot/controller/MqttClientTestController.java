package com.lj.iot.controller;

import com.alibaba.fastjson.JSONObject;
import com.lj.iot.config.DevProperties;
import com.lj.iot.mqtt.client.LjMqttClient;
import com.lj.iot.vo.CommonResultVo;
import com.lj.iot.vo.MqttMessageVo;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;

/**
 *  mqtt消息重放测试
 * @author ykl
 * @since 2024/1/30
 */

@RestController
@Slf4j
public class MqttClientTestController {

    @Resource
    private ScheduledExecutorService scheduledExecutorService;
    @Resource
    private LjMqttClient ljMqttClient;

    private List<MqttMessageVo> mqttMessageVoList;

    //发送者保证要发送的内容的deviceId准备性
    @PostMapping("/mqtt/client/open/test/device/startSendTestMqttMsg")
    @ApiOperation("发送预设的mqtt消息")
    public CommonResultVo startSendTestMqttMsg(@RequestBody String body){

        try {
            mqttMessageVoList = JSONObject.parseArray(body,MqttMessageVo.class);
        }catch (Exception e){
            return CommonResultVo.FAILURE_MSG("数据解析错误!");
        }
        if(CollectionUtils.isEmpty(mqttMessageVoList)){
            return CommonResultVo.FAILURE_MSG("发送命令列表不可为空!");
        }
        //预处理，把topic中的设备id替换成目标设备id
        if(CollectionUtils.isEmpty(mqttMessageVoList)){
            //默认值
            return CommonResultVo.FAILURE_MSG("发送命令列表为空，请先设置要发送的内容!");
        }

        if(CollectionUtils.isEmpty(mqttMessageVoList)){
            return CommonResultVo.FAILURE_MSG("待发测试消息为空!");
        }

        int count = 10;
        while(!ljMqttClient.isConnected()&&count>=0){
            try {
                count -- ;
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        //最多等10s
        if(!ljMqttClient.isConnected()){
            return CommonResultVo.FAILURE_MSG("mqtt客户端未连接!");
        }

        scheduledExecutorService.submit(this::sendTask);

        return CommonResultVo.SUCCESS();
    }

    private void sendTask(){
        log.info("sendTask start...");
        if(CollectionUtils.isEmpty(mqttMessageVoList)){
            return;
        }
        mqttMessageVoList.sort(new Comparator<MqttMessageVo>() {
            @Override
            public int compare(MqttMessageVo o1, MqttMessageVo o2) {
                return (int)(o1.getUtc()-o2.getUtc());
            }
        });
        long lastSendUtc = 0;
        for(MqttMessageVo vo:mqttMessageVoList){

            if(!ljMqttClient.isConnected()){
                log.error("sendTask break...mqtt client disconnect...");
                break;
            }
            if(vo.getType() == 0){
                continue;
            }
            if(lastSendUtc == 0){
                ljMqttClient.publish(vo.getTopic(),vo.getPayload(),1);
                lastSendUtc = vo.getUtc();
                continue;
            }
            long gap = vo.getUtc()-lastSendUtc;
            if(gap <= 0){
                ljMqttClient.publish(vo.getTopic(),vo.getPayload(),1);
                lastSendUtc = vo.getUtc();
                continue;
            }
            if(gap > 1000){
                //超出1s的只休眠一秒
                try {
                    Thread.sleep(1000);
                    ljMqttClient.publish(vo.getTopic(),vo.getPayload(),1);
                    lastSendUtc = vo.getUtc();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }else{
                try {
                    Thread.sleep(gap);
                    ljMqttClient.publish(vo.getTopic(),vo.getPayload(),1);
                    lastSendUtc = vo.getUtc();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        log.info("sendTask end...");
    }

}
