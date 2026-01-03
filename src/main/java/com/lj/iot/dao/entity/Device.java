package com.lj.iot.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "device", autoResultMap = true)
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 设备秘钥
     */
    private String secret;

    /**
     * 硬件地址
     */
    private String batchCode;

    /**
     * 0未激活，1已激活
     */
    private Boolean status;

    /**
     * 是否导入emqx，用于mqtt连接鉴权
     */
    private Boolean uploadEmqx;

    /**
     * 设备版本
     */
    private String version;


    /**
     * 激活时间
     */
    private LocalDateTime activationTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否设置 1是 0否
     */
    private Integer isSetting;

    /**
     * 设置数量
     */
    private Integer settingNumber;

    @TableField(exist = false)
    private UserDevice userDevice;

    @TableField(exist = false)
    private String bindUserMobile;


}
