package com.lj.iot.util;

/**
 * @author ykl
 * @since 2024/1/23
 */
import cn.hutool.core.collection.CollectionUtil;
import com.lj.iot.vo.MqttMessageVo;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttTopic;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.stream.Collectors;

@Slf4j
public class FixedSizeQueue {

    private final Deque<MqttMessageVo> queue;
    private final int maxSize;

    public FixedSizeQueue(int maxSize){
        this.queue = new ArrayDeque<>(maxSize);
        this.maxSize = maxSize;
    }

    @Synchronized
    public void  push(MqttMessageVo item) {

        //心跳消息只保留最近的一条
        if(MqttTopic.isMatched("sys/+/+/thing/event/topology/line", item.getTopic())){
            queue.removeIf(x->{
               return MqttTopic.isMatched("sys/+/+/thing/event/topology/line", x.getTopic());
            });
        }else if(MqttTopic.isMatched("sys/+/+/thing/event/topology/line_reply", item.getTopic())){
            queue.removeIf(x->{
                return MqttTopic.isMatched("sys/+/+/thing/event/topology/line_reply", x.getTopic());
            });
        }else if(MqttTopic.isMatched("sys/+/+/thing/service/login/token", item.getTopic())){
            queue.removeIf(x->{
                return MqttTopic.isMatched("sys/+/+/thing/service/login/token", x.getTopic());
            });
        }
        if (queue.size() < maxSize) {
            queue.add(item);
        } else {
            queue.removeFirst();
            queue.add(item);
        }
    }

    public MqttMessageVo pop() {
        return queue.pollLast();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }

    public List<MqttMessageVo> getAll(){

        List<MqttMessageVo> list =   new ArrayList<>(queue);
        list.sort(new Comparator<MqttMessageVo>() {
            @Override
            public int compare(MqttMessageVo o1, MqttMessageVo o2) {
                return (int)(o2.getUtc() - o1.getUtc());
            }
        });
        return list;
    }

    public void clear(){
        queue.clear();
    }

    public static void main(String[] args){

    }
}
