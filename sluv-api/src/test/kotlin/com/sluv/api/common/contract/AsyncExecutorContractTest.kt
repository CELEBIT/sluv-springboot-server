package com.sluv.api.common.contract

import com.sluv.api.config.AsyncConfig
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

class AsyncExecutorContractTest {
    @Test
    fun asyncExecutorsKeepCapacityAndThreadNames() {
        // given
        val config = AsyncConfig()
        // when
        val async = config.getAsyncExecutor() as ThreadPoolTaskExecutor
        val redis = config.getRedisExecutor() as ThreadPoolTaskExecutor
        val alarm = config.getAlarmExecutor() as ThreadPoolTaskExecutor
        // then
        assertPool(async, "Sluv-Async-Thread-")
        assertPool(redis, "Sluv-Redis-Thread-")
        assertPool(alarm, "Sluv-Alarm-Thread-")
    }

    private fun assertPool(pool: ThreadPoolTaskExecutor, prefix: String) {
        try {
            assertEquals(30, pool.corePoolSize)
            assertEquals(60, pool.maxPoolSize)
            assertEquals(600, pool.queueCapacity)
            assertEquals(prefix, pool.threadNamePrefix)
        } finally {
            pool.shutdown()
        }
    }
}
