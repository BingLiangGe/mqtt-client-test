package com.lj.iot.mqtt;

import com.lj.iot.config.DevProperties;
import com.lj.iot.enums.MqttTopicEnum;
import com.lj.iot.mqtt.client.LjMqttClient;
import com.lj.iot.mqtt.client.MqttProperties;
import com.lj.iot.util.FixedSizeQueue;
import com.lj.iot.util.LjUtils;
import com.lj.iot.vo.CommonException;
import com.lj.iot.vo.CommonResultVo;
import com.lj.iot.vo.MqttMessageVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author ykl
 * @since 2023/9/25
 */
@Component
@Slf4j
public class MqttSub {

    @Resource
    private LjMqttClient ljMqttClient;
    @Resource
    private DevProperties devProperties;

    private FixedSizeQueue msgQueue =  new FixedSizeQueue(1000);
    private ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private String productId= "213350486";
    private String deviceId = "15ec38fc49b7";
    private String appId = "dev";

    public List<MqttMessageVo> latestMqttMsg(){
        return msgQueue.getAll();
    }

    public String getAppId(){
        return appId;
    }

    public void setMonitorDevice(String appId,String productId,String deviceId){

        if(!StringUtils.isAnyBlank(this.productId,this.deviceId)){
            ljMqttClient.unSubscribe(String.format("$SYS/brokers/+/clients/%s/disconnected",this.deviceId));
            ljMqttClient.unSubscribe(String.format("sys/%s/%s/#",this.productId,this.deviceId));
        }

        if(!this.appId.equals(appId)){
            MqttProperties mqttProperties = devProperties.getMqttClientMap().get(appId);
            log.info("setMonitorDevice mqtt reconnect {}",mqttProperties);
            if(mqttProperties == null){
                throw  new CommonException(-1,"配置错误! 没有该appId的配置参数! appId="+appId);
            }
            ljMqttClient.reconnect(mqttProperties);
            msgQueue.clear();
            this.appId = appId;
        }

        if(!deviceId.equals(this.deviceId)){
            msgQueue.clear();
        }
        this.productId = productId;
        this.deviceId = deviceId;
        int count = 10;
        //最多等10s
        while(!ljMqttClient.isConnected()&&count>=0){
            try {
                count -- ;
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if(!ljMqttClient.isConnected()){
            throw  new CommonException(-1,"mqtt client连接超时! appId="+appId);
        }
        subscribe();
    }

    public void subscribe() {

        if(StringUtils.isAnyBlank(this.productId,this.deviceId)){
            return;
        }
        log.info("subscribe {} {}",productId,deviceId);
        ljMqttClient.subscribe(String.format("$SYS/brokers/+/clients/%s/disconnected",this.deviceId), 0, new IMqttMessageListener() {
            @Override
            public void messageArrived(String s, MqttMessage mqttMessage) throws Exception {
                log.info("messageArrived {} {}",s,mqttMessage);
                msgQueue.push(MqttMessageVo.builder()
                        .topic(s)
                        .payload(mqttMessage.toString())
                        .time(LjUtils.nowStr())
                        .utc(System.currentTimeMillis())
                        .type(0)
                        .desc("设备端mqtt client断开连接")
                        .build());
            }
        });

        ljMqttClient.subscribe(String.format("$SYS/brokers/+/clients/%s/connected",this.deviceId), 0, new IMqttMessageListener() {
            @Override
            public void messageArrived(String s, MqttMessage mqttMessage) throws Exception {
                log.info("messageArrived {} {}",s,mqttMessage);
                msgQueue.push(MqttMessageVo.builder()
                        .topic(s)
                        .payload(mqttMessage.toString())
                        .time(LjUtils.nowStr())
                        .utc(System.currentTimeMillis())
                        .type(0)
                        .desc("设备端mqtt client连接成功")
                        .build());
            }
        });

        ljMqttClient.subscribe(String.format("sys/%s/%s/#",this.productId,this.deviceId), 0, new IMqttMessageListener() {
            @Override
            public void messageArrived(String s, MqttMessage mqttMessage) throws Exception {
                log.info("messageArrived {} {}",s,mqttMessage);
                MqttTopicEnum mqttTopicEnum = MqttTopicEnum.matchTopicInfo(s);
                msgQueue.push(MqttMessageVo.builder()
                        .topic(s)
                        .payload(mqttMessage.toString())
                        .time(LjUtils.nowStr())
                        .utc(System.currentTimeMillis())
                        .type(mqttTopicEnum!=null?mqttTopicEnum.getType():-1)
                        .desc(mqttTopicEnum!=null?mqttTopicEnum.getDesc():"")
                        .build());
            }
        });

    }

}
