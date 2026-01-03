package com.lj.iot.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author ykl
 * @since 2024/1/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MqttMessageVo {

    private String topic;

    private String payload;

    private String time;

    private Long utc;

    private Integer type;

    private String desc;

}
