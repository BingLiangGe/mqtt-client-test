package com.lj.iot.mqtt;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.lj.iot.config.DevProperties;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class StartListener implements ApplicationListener<ApplicationReadyEvent> {

    @Resource
    private MqttSub mqttSub;
    @Resource
    private DevProperties devProperties;

    @Override
    public void onApplicationEvent(@NotNull ApplicationReadyEvent applicationReadyEvent) {

        log.info("onApplicationEvent start ....devProperties = {}", JSONObject.toJSONString(devProperties, SerializerFeature.PrettyFormat));
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        mqttSub.subscribe();

    }
}