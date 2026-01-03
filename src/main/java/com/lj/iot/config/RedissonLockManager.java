package com.lj.iot.config;

import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author ykl
 * @since 2023/12/21
 */
@Component
public class RedissonLockManager {


    @Resource
    private RedissonClient redissonClient;

    /**
     * 获取读锁，高并发读取数据用,
     * 获取到锁后使用者自行使用
     *  不管适用何种lock，不管是否获取到锁，不管是否超时，都要调用unlock
     * lock
     * lock(timeout, TimeUnit.SECONDS)  如果在指定的timeout时间内没有获取到锁，那么这个方法会返回false，反之是true
     * tryLock(waitTime, leaseTime, TimeUnit.SECONDS) 最多等待waitTime 秒，获取后锁定leaseTime秒后自动解锁
     * unlock
     */
    public RLock getReadLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    //获取读写锁  读锁.readLock().lock()  获取写.writeLock().lock()
    public RReadWriteLock getReadWriteLock(String lockKey) {
        return  redissonClient.getReadWriteLock(lockKey);
    }

}
