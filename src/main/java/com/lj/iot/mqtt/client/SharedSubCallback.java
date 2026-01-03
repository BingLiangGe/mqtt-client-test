package com.lj.iot.mqtt.client;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;

import java.util.HashMap;
import java.util.Map;


@Slf4j
public class SharedSubCallback implements MqttCallback {

    private IMqttAsyncClient iMqttAsyncClient;
    private Map<String, IMqttMessageListener> topicFilterListeners;
    private Map<String, IMqttMessageListener> topicListeners = new HashMap<>();
    private Map<String, Integer> topicQos = new HashMap<>();

    public SharedSubCallback() {
        this.topicFilterListeners = new HashMap<>();
    }

    public SharedSubCallback(Map<String, IMqttMessageListener> topicFilterListeners) {
        this.topicFilterListeners = topicFilterListeners;
    }

    public void addSubscriber(String topicFilter, Integer qos, IMqttMessageListener listener) {
        if (this.topicFilterListeners == null) {
            this.topicFilterListeners = new HashMap<>();
        }
        if (isMatchedShareTopic(topicFilter)) {
            this.topicFilterListeners.put(topicFilter, listener);
        }
        this.topicListeners.put(topicFilter, listener);
        this.topicQos.put(topicFilter, qos);
    }

    public void delSubscriber(String topicFilter) {
        if (this.topicFilterListeners == null) {
            return;
        }
        if (isMatchedShareTopic(topicFilter)) {
            this.topicFilterListeners.remove(topicFilter);
        }
        this.topicListeners.remove(topicFilter);
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.info("connectionLost ---- ");
        this.reSubscribe();
    }

    public void reSubscribe() {

        if (iMqttAsyncClient == null) {
            return;
        }
        //connectionLost 回调会一直来,只用检查一次即可,没必要一直循环检查
        if(!iMqttAsyncClient.isConnected()){
            return;
        }
        log.info("mqtt已连接成功,重新订阅主题");
        for (Map.Entry<String, IMqttMessageListener> listenerEntry : topicListeners.entrySet()) {
            try {
                int qos = topicQos.get(listenerEntry.getKey());
                iMqttAsyncClient.subscribe(listenerEntry.getKey(), qos, listenerEntry.getValue());
            } catch (MqttException e) {
                log.error("Exception: " + e.getMessage());
            }
        }
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        log.debug("messageArrived:" + topic + ", message: " + message);
        for (Map.Entry<String, IMqttMessageListener> listenerEntry : topicFilterListeners.entrySet()) {
            String topicFilter = listenerEntry.getKey();
            if (isMatched(topicFilter, topic)) {
                listenerEntry.getValue().messageArrived(topic, message);
            }
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {

    }

    /**
     * @param topicFilter the topicFilter for mqtt
     * @param topic       the topic
     * @return boolean for matched
     */
    private boolean isMatched(String topicFilter, String topic) {
        if (topicFilter.startsWith("$local/")) {
            topicFilter = topicFilter.replaceFirst("\\$local/", "");
        } else if (topicFilter.startsWith("$queue/")) {
            topicFilter = topicFilter.replaceFirst("\\$queue/", "");
        } else if (topicFilter.startsWith("$share/group/")) {
            topicFilter = topicFilter.replaceFirst("\\$share/group/", "");
        } else if (topicFilter.startsWith("$share/")) {
            //topicFilter = topicFilter.replaceFirst("\\$share/", "");
            topicFilter = topicFilter.substring(topicFilter.indexOf("/",7)+1);
        }

        return MqttTopic.isMatched(topicFilter, topic);
    }

    private boolean isMatchedShareTopic(String topicFilter) {

        return (topicFilter.startsWith("$queue/") ||
                topicFilter.startsWith("$share/") ||
                topicFilter.startsWith("$local/"));
    }

    public void setiMqttAsyncClient(IMqttAsyncClient iMqttAsyncClient) {
        this.iMqttAsyncClient = iMqttAsyncClient;
    }
}
