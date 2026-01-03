package com.lj.iot.mqtt.client;


import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
public class ShareMqttAsyncClient extends MqttAsyncClient {

    private SharedSubCallback sharedSubCallback = new SharedSubCallback();
    private String sharePrefix = "";

    public static IMqttAsyncClient getMqttAsyncClient(final MqttProperties mqttProperties) {

        ShareMqttAsyncClient shareMqttAsyncClient = null;
        log.info("getMqttAsyncClient mqttProperties.getClientId() = {}",mqttProperties.getClientId());
        if (StringUtils.isEmpty(mqttProperties.getClientId())) {
            mqttProperties.setClientId(UUID.randomUUID().toString());
        }
        if (mqttProperties.getConnectOptions() == null) {
            mqttProperties.setConnectOptions(new MqttConnectOptions());
            mqttProperties.getConnectOptions().setAutomaticReconnect(mqttProperties.getAutomaticReconnect());
            mqttProperties.getConnectOptions().setCleanSession(mqttProperties.getCleanSession());
            mqttProperties.getConnectOptions().setUserName(mqttProperties.getUsername());
            mqttProperties.getConnectOptions().setPassword(mqttProperties.getPassword().toCharArray());
            mqttProperties.getConnectOptions().setKeepAliveInterval(mqttProperties.getKeepAliveInterval());
            mqttProperties.getConnectOptions().setConnectionTimeout(mqttProperties.getConnectionTimeout());
            mqttProperties.getConnectOptions().setMaxInflight(mqttProperties.getMaxInflight());
        }

        log.info("mqttProperties {}", mqttProperties);

        try {
            MemoryPersistence persistence = new MemoryPersistence();

            shareMqttAsyncClient = new ShareMqttAsyncClient(mqttProperties.getBroker(), mqttProperties.getClientId(), persistence);
            shareMqttAsyncClient.setSharePrefix(mqttProperties.getShareSubscribePrefix());
            final ShareMqttAsyncClient finalShareMqttAsyncClient = shareMqttAsyncClient;
            final ExecutorService executorService = Executors.newSingleThreadExecutor();
            executorService.execute(() -> {
                connect(finalShareMqttAsyncClient,mqttProperties);
            });
            // 在程序结束时关闭线程池
            Runtime.getRuntime().addShutdownHook(new Thread(executorService::shutdown));

        } catch (Exception e) {
            e.printStackTrace();
        }
        return shareMqttAsyncClient;
    }

    private static void connect(ShareMqttAsyncClient finalShareMqttAsyncClient,MqttProperties mqttProperties){

        int perTime = 500;
        int totalCount = mqttProperties.getConnectionTimeout() * 1000 / (perTime);
        int count;
        try {
            finalShareMqttAsyncClient.connect(mqttProperties.getConnectOptions());
            count = 0;
            while (!finalShareMqttAsyncClient.isConnected()) {
                Thread.sleep(perTime);
                count++;
                log.info("等待mqtt连接----{}",mqttProperties.getBroker());
                if (count > totalCount) {
                    break;
                }
            }
        } catch (Exception e) {
            log.info(" 连接错误, Exception: " + e.getMessage());
            e.printStackTrace();
        }
        if(finalShareMqttAsyncClient.isConnected()){
            log.info("mqtt已连接--! {}",mqttProperties.getBroker());
            finalShareMqttAsyncClient.reSubscribe();
        }
    }

    public void setSharePrefix(String sharePrefix) {
        this.sharePrefix = sharePrefix;
    }

    public ShareMqttAsyncClient(String serverURI, String clientId) throws MqttException {
        super(serverURI, clientId);
        super.setCallback(sharedSubCallback);
        sharedSubCallback.setiMqttAsyncClient(this);
    }

    public ShareMqttAsyncClient(String serverURI, String clientId, MqttClientPersistence persistence) throws MqttException {
        super(serverURI, clientId, persistence);
        super.setCallback(sharedSubCallback);
        sharedSubCallback.setiMqttAsyncClient(this);
    }

    public ShareMqttAsyncClient(String serverURI, String clientId, MqttClientPersistence persistence, MqttPingSender pingSender) throws MqttException {
        super(serverURI, clientId, persistence, pingSender);
        super.setCallback(sharedSubCallback);
        sharedSubCallback.setiMqttAsyncClient(this);
    }

    public ShareMqttAsyncClient(String serverURI, String clientId, MqttClientPersistence persistence, MqttPingSender pingSender, ScheduledExecutorService executorService) throws MqttException {
        super(serverURI, clientId, persistence, pingSender, executorService);
        super.setCallback(sharedSubCallback);
        sharedSubCallback.setiMqttAsyncClient(this);
    }

    @Override
    public IMqttToken subscribe(String topicFilter, int qos, Object userContext, IMqttActionListener callback, IMqttMessageListener messageListener) throws MqttException {

        String subTopic = topicFilter;
        if( (!StringUtils.isEmpty(sharePrefix)) && (!topicFilter.startsWith(sharePrefix)) ){
            subTopic = sharePrefix + topicFilter;
        }
        log.info(String.format("subscribe:%s,qos:%d", subTopic, qos));
        sharedSubCallback.addSubscriber(subTopic, qos, messageListener);
        return super.subscribe(subTopic, qos, userContext, callback, messageListener);
    }

    @Override
    public IMqttToken subscribe(String topicFilter, int qos, IMqttMessageListener messageListener) throws MqttException {

        String subTopic = topicFilter;
        if( (!StringUtils.isEmpty(sharePrefix)) && (!topicFilter.startsWith(sharePrefix)) ){
            subTopic = sharePrefix + topicFilter;
        }
        log.info(String.format("subscribe:%s,qos:%d", subTopic, qos));
        sharedSubCallback.addSubscriber(subTopic, qos, messageListener);
        return super.subscribe(subTopic, qos, messageListener);

    }

    @Override
    public IMqttDeliveryToken publish(String topic, byte[] payload, int qos, boolean retained) throws MqttException, MqttPersistenceException {

        log.info(String.format("publish:%s,body:%s,qos:%d", topic, new String(payload), qos));
        return super.publish(topic, payload, qos, retained);
    }

    @Override
    public IMqttDeliveryToken publish(String topic, MqttMessage message) throws MqttException, MqttPersistenceException {
        log.info(String.format("publish:%s,body:%s,qos:%d", topic, message, message.getQos()));
        return super.publish(topic, message);
    }

    @Override
    public IMqttToken unsubscribe(String topicFilter) throws MqttException {

        sharedSubCallback.delSubscriber(topicFilter);
        return super.unsubscribe(topicFilter);
    }

    public void reSubscribe() {

        sharedSubCallback.reSubscribe();
    }
}
