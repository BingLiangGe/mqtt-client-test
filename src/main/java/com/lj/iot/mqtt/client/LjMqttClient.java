package com.lj.iot.mqtt.client;

import com.lj.iot.config.DevProperties;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttAsyncClient;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class LjMqttClient {

    @Resource
    private ExecutorService executorService;
    @Resource
    private DevProperties devProperties;

    private IMqttAsyncClient iMqttAsyncClient;

    @PostConstruct
    public void init(){
        MqttProperties mqttProperties = new MqttProperties();
        mqttProperties.setBroker(devProperties.getMqttClientMap().get("dev").getBroker());
        mqttProperties.setClientId(devProperties.getMqttClientMap().get("dev").getClientId());
        mqttProperties.setUsername(devProperties.getMqttClientMap().get("dev").getUsername());
        mqttProperties.setPassword(devProperties.getMqttClientMap().get("dev").getPassword());
        iMqttAsyncClient = ShareMqttAsyncClient.getMqttAsyncClient(mqttProperties);
    }

    public boolean isConnected(){
        if(iMqttAsyncClient == null){
            return false;
        }
        return iMqttAsyncClient.isConnected();
    }

    public void reconnect(MqttProperties param){
        try {
            if(iMqttAsyncClient != null){
                iMqttAsyncClient.disconnect();
            }
            MqttProperties mqttProperties = new MqttProperties();
            mqttProperties.setBroker(param.getBroker());
            mqttProperties.setClientId(param.getUsername());
            mqttProperties.setUsername(param.getUsername());
            mqttProperties.setPassword(param.getPassword());
            iMqttAsyncClient = ShareMqttAsyncClient.getMqttAsyncClient(mqttProperties);
        } catch (Exception e) {
            e.printStackTrace();
            log.info(e.getMessage());
        }
    }

    public void unSubscribe(String topicName){
        try {
            iMqttAsyncClient.unsubscribe(topicName);

        } catch (MqttException e) {
            e.printStackTrace();
            log.info(e.getMessage());
        }
    }

    public void subscribe(String topicName, int qos, IMqttMessageListener iMqttMessageListener) {
        try {
            iMqttAsyncClient.subscribe(topicName, qos, (topic, message) -> executorService.submit(() -> {
                // log.info(String.format("topic:%s, message:%s", topic, message ) );
                try {
                    iMqttMessageListener.messageArrived(topic, message);
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error(e.getMessage());
                }
            }));
        } catch (MqttException e) {
            e.printStackTrace();
            log.info(e.getMessage());
        }
    }

    public void publish(String topic, byte[] payload, int qos) {
        try {
            iMqttAsyncClient.publish(topic, payload, qos, false);
        } catch (MqttException e) {
            e.printStackTrace();
            log.error(e.getMessage());
        }
    }

    public void publish(String topic, String payload, int qos) {
        try {
            iMqttAsyncClient.publish(topic, payload.getBytes(StandardCharsets.UTF_8), qos, false);
        } catch (MqttException e) {
            e.printStackTrace();
            log.error(e.getMessage());
        }
    }

    public void publish(String topic, String payload) {
        try {
            iMqttAsyncClient.publish(topic, payload.getBytes(StandardCharsets.UTF_8), 0, false);
        } catch (MqttException e) {
            e.printStackTrace();
            log.error(e.getMessage());
        }
    }


}
