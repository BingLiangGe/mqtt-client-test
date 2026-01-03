package com.lj.iot.config;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicInteger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class RedisManager{

    @Resource
    private RedisTemplate<String, Object> template;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public boolean set(String key, Object value) {
        try {
            template.opsForValue().set(key, value);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    //单位s
    public boolean set(String key, Object value, int expire) {
        try {
            this.template.opsForValue().set(key, value);
            this.template.expire(key, expire, TimeUnit.SECONDS);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }


    public Object get(String key) {
        return template.opsForValue().get(key);
    }


    public void delete(String key) {
        template.delete(key);
    }

    public boolean expire(String key, int expire) {
        return template.expire(key, expire, TimeUnit.SECONDS);
    }

    public boolean setString(String key, String value) {

        try {
            stringRedisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }


    public boolean setString(String key, String value, int expire) {

        try {
            stringRedisTemplate.opsForValue().set(key, value,expire,TimeUnit.SECONDS);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }


    public String getString(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }


    /**
     * 获取原子增长数字 （先增长1L再返回数字）
     */
    public int incrementAndGet(String key) {
        return new RedisAtomicInteger(key, template.getConnectionFactory()).incrementAndGet();
    }

}
