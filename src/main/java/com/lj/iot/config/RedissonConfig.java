package com.lj.iot.config;

import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PreDestroy;
import java.util.Arrays;

/**
 <dependency>
 <groupId>org.redisson</groupId>
 <artifactId>redisson</artifactId>
 <version>3.18.0</version>
 </dependency>
 */
@Slf4j
@Component
public class RedissonConfig {

    private static StringCodec stringCodec = new StringCodec(CharsetUtil.UTF_8);
    private final RedisProperties redisProperties;
    private RedissonClient redissonClient;

    @Autowired
    public RedissonConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }



    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.setCodec(stringCodec);
        if (redisProperties.getCluster() != null && !CollectionUtils.isEmpty(redisProperties.getCluster().getNodes())) {
            ClusterServersConfig clusterServersConfig = config.useClusterServers()
                    .setScanInterval(6000);
            log.info("redisson cluster create: {}", Arrays.toString(redisProperties.getCluster().getNodes().toArray()));
            for (String node : redisProperties.getCluster().getNodes()) {
                clusterServersConfig.addNodeAddress("redis://" + node).setPassword(redisProperties.getPassword());
            }
        } else {
            String addr = "redis://" + redisProperties.getHost() + ":" + redisProperties.getPort();
            log.info("redisson create: {}", addr);
            config
                    .useSingleServer()
                    .setAddress(addr)
                    .setPassword(redisProperties.getPassword())
                    .setDatabase(redisProperties.getDatabase());
        }
        redissonClient = Redisson.create(config);
        return redissonClient;
    }

    @PreDestroy
    public void close(){
        redissonClient.shutdown();
        log.info("redisson closed [{}]",redissonClient.isShutdown());
    }
}
