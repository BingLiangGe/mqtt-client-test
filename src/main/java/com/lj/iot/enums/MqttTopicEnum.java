package com.lj.iot.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/**
 * @author ykl
 * @since 2024/1/27
 */
@Getter
@AllArgsConstructor
public enum MqttTopicEnum {

    //上行消息
    TOPIC_CLIENT_DISCONNECT("$SYS/brokers/+/clients/+/disconnected", 0,"设备端mqtt client断开连接"),
    TOPIC_NETWORK("sys/+/+/thing/event/topology/network", 0,"设备WIFI连接属性上报"),
    TOPIC_PROPERTY_POST("sys/+/+/thing/event/property/post", 0,"设备属性变化上报"),
    TOPIC_TOPOLOGY_SUB_DEVICE_CMD_REPLY("sys/+/+/thing/service/topology/subdevicet_reply", 0,"查询主控下子设备列表指令回复"),
    TOPIC_TOPOLOGY_SUB_DEVICE_REPLY("sys/+/+/thing/service/topology/subdevice_reply", 0,"主控下子设备列表上报"),
    EVENT_SOS("sys/+/+/thing/event/sos/post_reply", 0,"救援"),
    EVENT_SUB_DEVICE_OFFLINE("sys/+/+/thing/event/offline/code", 0,"设备红外离线码"),
    EVENT_SUB_DEVICE_TRIGGER("sys/+/+/thing/event/topology/trigger", 0, "请求场景列表"),
    EVENT_SUB_PLAYER_REPLY("sys/+/+/thing/service/device/player_reply", 0, "语音播报控制回复"),
    EVENT_SUB_DEVICE_NETWORK("sys/+/+/thing/event/offline/network_reply", 0,"设备配网成功上报网络信息"),
    EVENT_SUB_DEVICE_BIND_SUCCESS("sys/+/+/thing/event/offline/bind_success_reply", 0,"设备绑定成功上报版本"),
    EVENT_DEVICE_HASH("sys/+/+/thing/event/device/hash", 0,"子设备三元组hash(子设备扫描结果返回)"),
    EVENT_TRIGGER_SUCCESS("sys/+/+/thing/event/topology/trigger_success", 0, "离线场景执行成功"),
    EVENT_TOPOLOGY_LIST("sys/+/+/thing/event/topology/list_reply", 0,"网关获取topology关系"),
    EVENT_SUB_DEVICE_REGISTER("sys/+/+/thing/event/register_reply",0, "子设备的MQTT动态注册"),
    SERVICE_TOPOLOGY_ADD_REPLY("sys/+/+/thing/service/topology/add_reply", 0,"mesh设备添加响应"),
    SERVICE_TOPOLOGY_OTA_REPLY("sys/+/+/thing/service/topology/ota_reply", 0,"OTA升级版本信息上报"),
    SERVICE_LOGIN_TOKEN_REPLY("sys/+/+/thing/service/login/token_reply", 0,"token信息下发回复"),
    SERVICE_MUSIC_CHANGE_REPLY("sys/+/+/thing/service/music/change_reply", 0,"音乐改变返回"),
    LINE_REPLY("sys/+/+/thing/event/topology/line", 0,"设备在线状态上报(相当于心跳)"),
    SERVICE_TOPOLOGY_DELETE_REPLY("sys/+/+/thing/service/topology/delete_reply", 0,"mesh设备删除响应"),
    LOCK_REPLY("sys/+/+/thing/service/device/lock_reply",0,"设备锁定状态上报"),


    //下行消息
    EVENT_SUB_DEVICE_OFFLINE_REPLY("sys/+/+/thing/event/offline/code_reply",1, "设备红外离线码回复"),
    EVENT_DEVICE_HASH_REPLY("sys/+/+/thing/event/device/hash_reply", 1,"子设备扫描结果返回回复"),
    EVENT_SUB_DEVICE_LINE("sys/+/+/thing/event/topology/line_reply", 1,"设备心跳回复"),
    TOPIC_PROPERTY_SET("sys/+/+/thing/service/property/set", 1,"设备属性设置指令下发(常用于开/关子设备)"),
    TOPIC_TRIGGER_CLOCK("sys/+/+/thing/service/trigger/clock", 1,"主控锁定-解锁指令下发(enable值 0-解锁 1-锁定) or 闹钟触发,语音播报"),
    TOPIC_PROPERTY_POST_REPLY("sys/+/+/thing/event/property/post_reply", 1,"设备属性变化上报回复"),
    TOPIC_TOPOLOGY_SUB_DEVICE("sys/+/+/thing/service/topology/subdevice", 1,"查询主控下子设备列表"),
    TOPIC_TOPOLOGY_TRIGGER_SET("sys/+/+/thing/service/trigger_reply", 1,"下发场景数据"),
    PUB_TOPOLOGY_NO_EXIST_DEVICE("sys/+/+/thing/service/device/no_exist", 1,"通知当前主控设备未绑定用户!"),
    PUB_IR_OR_RF_CODE("sys/+/+/thing/service/signal/set", 1,"发送红外码"),
    PUB_LOGIN_TOKEN("sys/+/+/thing/service/login/token", 1,"下发登录TOKEN"),
    PUB_TOPOLOGY_DELETE("sys/+/+/thing/service/topology/delete", 1,"云端删除设备的拓扑关系(删除子设备关联关系)"),
    PUB_TOPOLOGY_ADD("sys/+/+/thing/service/topology/add", 1,"云端设备的拓扑关系(添加子设备关联关系)"),
    PUB_DEVICE_SCAN("sys/+/+/thing/service/device/scan", 1,"请求主动扫描(蓝牙搜索子设备)"),
    PUB_DEVICE_UPDATE("sys/+/+/thing/service/device/update", 1,"设备消息推送(设备名称等属性变更)"),
    PUB_RESTART("sys/+/+/thing/service/device/restart", 1,"云端控制设备重启"),
    PUB_RESET("sys/+/+/thing/service/device/reset", 1,"云端控制设备mesh重置"),
    PUB_BIND_DEVICE("sys/+/+/thing/service/device/bind", 1,"云端控制设备互控绑定"),
    PUB_MUSIC_CHANGE("sys/+/+/thing/service/music/change", 1,"音乐切换"),
    TOPOLOGY_MESH_UNBIND("sys/+/+/thing/service/topology/mesh/unbind", 1,"未绑定子设备列表[绑定设备前，请求可绑定的设备]"),
    PUB_RF_KEY_CHANGE("sys/+/+/thing/service/rfKey/change", 1,"射频码修改"),
    PUB_SCENE_CHANGE("sys/+/+/thing/service/scene/change", 1,"场景修改"),
    PUB_SCENE_TRIGGER("sys/+/+/thing/service/scene/change", 1,"场景触发"),
    PUB_DEVICE_ADD("sys/+/+/thing/service/device/add", 1,"设备添加"),
    PUB_DEVICE_CHANGE("sys/+/+/thing/service/device/change",1, "设备变动"),
    PUB_HOME_CHANGE("sys/+/+/thing/service/home/change", 1,"家修改"),
    PUB_DEVICE_OTA("sys/+/+/thing/service/topology/ota", 1,"OTA升级"),
    ADD_DEVICE_BIND("sys/+/+/thing/service/device/bind_3362", 1,"3326绑定子设备"),
    ADD_DEVICE_EDIT("sys/+/+/thing/service/device/edit", 1,"编辑设备"),
    PUB_DEVICE_APP("sys/+/+/thing/service/topology/app", 1,"3326推送最新安装包"),
    ADD_ROOM_EDIT("sys/+/+/thing/service/room/edit", 1,"编辑房间"),
    ADD_DEVICE_RFDATA("sys/+/+/thing/service/device/rfData", 1,"射频学码"),
    PUB_RF_CODE("sys/+/+/thing/service/signal/study", 1,"学习射频码"),
    PUB_SUB_DEVICE_NETWORK("sys/+/+/thing/event/topology/network_reply", 1,"通知设备配网成功后上报网络信息"),
    PUB_SUB_BIND_SUCCESS("sys/+/+/thing/event/topology/bind_success_reply", 1,"通知设备绑定成功后上报版本"),
    TRIGGER("sys/+/+/thing/event/topology/trigger", 1,"场景数据请求"),
    ;

    private final String topicFilter;
    //0-上行消息 1-下行消息
    private final Integer type;

    private final String desc;

    public static MqttTopicEnum matchTopicInfo(String topic){

        for(MqttTopicEnum item:MqttTopicEnum.values()){

            if(MqttTopic.isMatched(item.getTopicFilter(), topic)){
                return item;
            }
        }
        return null;
    }
}

