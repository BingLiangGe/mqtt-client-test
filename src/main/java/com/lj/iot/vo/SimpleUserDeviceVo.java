package com.lj.iot.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ykl
 * @since 2024/1/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("用户设备详情")
public class SimpleUserDeviceVo {

    @ApiModelProperty("设备id")
    private String deviceId;

    @ApiModelProperty("产品id")
    private String productId;

    @ApiModelProperty("用户自定义名称")
    private String customName;

    @ApiModelProperty("设备对应产品名称")
    private String deviceName;

    @ApiModelProperty("用户Id")
    private String userId;

    @ApiModelProperty("家庭id or 房间id")
    private Long homeId;

    @ApiModelProperty("设备状态在线true,离线false")
    private Boolean status;

    @ApiModelProperty("设备开关状态 true-开 false-关")
    private Boolean openStatus;

}
