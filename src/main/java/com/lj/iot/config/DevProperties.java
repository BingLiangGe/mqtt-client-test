package com.lj.iot.config;

import com.lj.iot.mqtt.client.MqttProperties;
import com.lj.iot.vo.AppVo;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author ykl
 * @since 2024/1/23
 */
@Data
@Component
@ConfigurationProperties(prefix = "lj.mqtt-client-test")
public class DevProperties {

    private Map<String, MqttProperties> mqttClientMap;

    private List<AppVo> appList;

    //主控产品id
    private String masterProductId = "213350486";

}
