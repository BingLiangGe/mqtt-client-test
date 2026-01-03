package com.lj.iot.config;

import io.netty.util.NettyRuntime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.*;

@Slf4j
@EnableAsync
@Configuration
public class AsyncTaskExecutePool implements AsyncConfigurer {


    @Bean
    public ExecutorService executorService() {
        return new ThreadPoolExecutor(5,
                40, 300, TimeUnit.SECONDS,
                new ArrayBlockingQueue<Runnable>(1000),
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    @Bean
    public ScheduledExecutorService scheduledExecutorService() {
        return Executors.newScheduledThreadPool(5);
    }

    @Override
    public Executor getAsyncExecutor() {

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //核心线程池大小 根据机器的cpu数设置
        executor.setCorePoolSize(8);
        //最大线程数
        log.info("AsyncConfigurer NettyRuntime.availableProcessors() = {}", NettyRuntime.availableProcessors());
        executor.setMaxPoolSize(Math.max(1, NettyRuntime.availableProcessors() * 2));
        //队列容量,根据服务器的内存容量设置,不要设置过大，防止OOM
        executor.setQueueCapacity(5000);
        //活跃时间
        executor.setKeepAliveSeconds(20);
        //线程名字前缀
        executor.setThreadNamePrefix("AsyncTaskExecutePool-");
        // setRejectedExecutionHandler：当pool已经达到max size的时候，如何处理新任务
        // CallerRunsPolicy：不在新线程中执行任务，而是由调用者所在的线程来执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 可在这初始化，也可以不初始化，在调用的时候再初始化
        executor.initialize();
        return executor;
    }

    /**
     * 异步任务中异常处理
     *
     * @return
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new AsyncUncaughtExceptionHandler() {
            @Override
            public void handleUncaughtException(Throwable arg0, Method arg1, Object... arg2) {
                log.error("==========================handleUncaughtException" + arg0.getMessage() + "=======================", arg0);
                log.error("exception method:" + arg1.getName());
            }
        };
    }
}

