package com.lj.iot.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author ykl
 * @since 2024/1/24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("升级检查结果")
public class UpgradeCheckRetVo {

    @ApiModelProperty("上一次升级任务下发的设备Id列表")
    private List<String> allList;

    @ApiModelProperty("升级指定版本成功的设备列表")
    private List<String> successList;

    @ApiModelProperty("等待指令下发的设备列表")
    private List<String> waitSendUpgradeList;

    @ApiModelProperty("还未升级到指定版本的设备列表")
    private List<String> failedList;

    @ApiModelProperty("还未升级成功的离线设备列表")
    private List<String> failedOfflineDeviceList;

}
