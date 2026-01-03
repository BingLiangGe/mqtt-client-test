package com.lj.iot.mqtt.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class MqttProperties {

    private String broker = "tcp://localhost:1883";
    private String clientId = "";
    private String username = "admin";
    private String password = "public";
    private Boolean automaticReconnect = true;
    private Integer connectionTimeout = 10;
    private Integer keepAliveInterval = 30;
    private Boolean cleanSession = false;
    //当 actualInFlight 的值大于 maxInflight 时，就会出现 "Too many publishes in progress" 的错误。
    //maxInflight 的值不能无限制地增加，需要根据实际情况进行调整。
    private Integer maxInflight = 20;

    /**
     * share subscribe use: "$queue/"
     * local subscribe use: "$local/"
     */
    private String shareSubscribePrefix = "";

    private MqttConnectOptions connectOptions;

}
