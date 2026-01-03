package com.lj.iot.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ykl
 * @since 2024/1/24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpgradeVo {

    @ApiModelProperty("固件下载地址")
    private String url;

    @ApiModelProperty("固件软件版本")
    private String softwareVersion;

    @ApiModelProperty("固件硬件版本")
    private String hardwareVersion;
}
