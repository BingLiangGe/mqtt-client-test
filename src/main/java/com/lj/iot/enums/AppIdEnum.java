package com.lj.iot.enums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;


@Getter
@AllArgsConstructor
public enum AppIdEnum {

    //4friend-4个朋友 hotelWechat-岭捷娱乐
    FOUR_FRIEND("4friend", "4个朋友"),
    HOTEL_WECHAT("hotelWechat", "岭捷娱乐"),
    HOTEL_APP("hotelApp", "家庭&酒店"),
    ;
    private final String appId;

    private final String desc;

    public static boolean isInValid(String appId) {
        return !allSet().contains(appId);
    }

    public static Set<String> allSet() {
        Set<String> ret = new HashSet<>();
        for (AppIdEnum item : AppIdEnum.values()) {
            ret.add(item.appId);
        }
        return ret;
    }

}
