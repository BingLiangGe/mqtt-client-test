package com.lj.iot.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author ykl
 * @since 2024/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpgradeCmdVo {

    private String sendUpgradeDeviceIds;

    private String url;

    private String softwareVersion;

    private String hardwareVersion;

}
