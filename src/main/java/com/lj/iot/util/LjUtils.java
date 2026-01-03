package com.lj.iot.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author ykl
 * @since 2023/10/16
 */
@Slf4j
public class LjUtils {

    /**
     * 一天的毫秒数
     */
    public static final long ONE_DAY_UTC_MS = 86400000L;

    public static String toJsonStr(Object obj){
        if(obj == null){
            return null;
        }
        try {
            return JSONObject.toJSONString(obj);
        }catch (Exception e){
            e.printStackTrace();
            log.error("toJsonStr error...{}",obj.toString());
        }
        return null;
    }

    public static List<String> toStrList(String str){
        if(StringUtils.isBlank(str)){
            return null;
        }
        try {
            return JSONObject.parseArray(str,String.class);
        }catch (Exception e){
            e.printStackTrace();
            log.error("toStrList error...{}",str);
        }
        return null;
    }

    public static Date getTodayZeroClockTime(){
        Calendar calendar = Calendar.getInstance();
        // 设置时间为0点0分0秒
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static Date addOneDay(Date date){
        return new Date(date.getTime()+ONE_DAY_UTC_MS);
    }

    public static Date addDays(Date date,int days){
        return new Date(date.getTime()+days*ONE_DAY_UTC_MS);
    }

    public static Date addHours(Date date,int hours){
        return new Date(date.getTime()+3600*1000L);
    }

    public static String nowStr(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }

    public static String toStr(Date date){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }

    public static String toStr(Date date,String format){
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(date);
    }

    public static Date toDate(String dateStr) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.parse(dateStr);
    }

    public static void checkDateFormat(String dateStr,String format) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        sdf.parse(dateStr);
    }

    public static List<String> arrToList(String[] arr){
        List<String> retList = new ArrayList<>();
        if(arr == null || arr.length<=0){
            return retList;
        }
        for(String s:arr){
            if(StringUtils.isBlank(s)){
                continue;
            }
            retList.add(s);
        }
        return retList;
    }

}
