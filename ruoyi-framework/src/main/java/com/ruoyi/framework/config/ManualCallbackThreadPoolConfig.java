package com.ruoyi.framework.config;

import com.ruoyi.common.constant.CallbackConstants;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 手动回传线程池配置
 */
@Configuration
public class ManualCallbackThreadPoolConfig
{
    @Bean(name = "manualCallbackExecutor")
    public ThreadPoolExecutor manualCallbackExecutor()
    {
        return new ThreadPoolExecutor(
                CallbackConstants.MANUAL_CALLBACK_POOL_CORE_SIZE,
                CallbackConstants.MANUAL_CALLBACK_POOL_CORE_SIZE,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(CallbackConstants.MANUAL_CALLBACK_POOL_QUEUE_SIZE),
                new ThreadFactory()
                {
                    private final AtomicInteger threadNumber = new AtomicInteger(1);

                    @Override
                    public Thread newThread(Runnable r)
                    {
                        return new Thread(r, "Manual-Callback-" + threadNumber.getAndIncrement());
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
    }
}

