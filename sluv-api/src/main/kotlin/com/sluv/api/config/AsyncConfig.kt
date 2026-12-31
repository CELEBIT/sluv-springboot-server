package com.sluv.api.config

import java.util.concurrent.Executor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

@Configuration
@EnableAsync
class AsyncConfig {
    @Bean(name = ["asyncThreadPoolExecutor"])
    fun getAsyncExecutor(): Executor {
        return createExecutor("Sluv-Async-Thread-")
    }

    @Bean(name = ["redisThreadPoolExecutor"])
    fun getRedisExecutor(): Executor {
        return createExecutor("Sluv-Redis-Thread-")
    }

    @Bean(name = ["alarmThreadPoolExecutor"])
    fun getAlarmExecutor(): Executor {
        return createExecutor("Sluv-Alarm-Thread-")
    }

    private fun createExecutor(prefix: String): ThreadPoolTaskExecutor {
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 30
        executor.maxPoolSize = 60
        executor.queueCapacity = 600
        executor.setThreadNamePrefix(prefix)

        executor.initialize()
        return executor
    }
}
