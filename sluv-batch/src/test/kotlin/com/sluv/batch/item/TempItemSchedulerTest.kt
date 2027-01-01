package com.sluv.batch.item

import com.sluv.domain.item.service.TempItemDomainService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.transaction.annotation.Transactional

class TempItemSchedulerTest {
    private val service = mock<TempItemDomainService>()
    private val scheduler = TempItemScheduler(service)

    @Test
    fun deletesItemsOlderThanNinetyDays() {
        // given: 만료 기간은 90일
        // when
        scheduler.deleteExpiredTempItem()
        // then
        verify(service).deleteAllByExpiredDate(90)
    }

    @Test
    fun propagatesDeletionFailure() {
        // given
        val failure = IllegalStateException("delete failed")
        doThrow(failure).whenever(service).deleteAllByExpiredDate(90)
        // when
        val actual = assertThrows(IllegalStateException::class.java) { scheduler.deleteExpiredTempItem() }
        // then
        assertSame(failure, actual)
    }

    @Test
    fun keepsMidnightScheduleAndTransaction() {
        // given
        val method = TempItemScheduler::class.java.getMethod("deleteExpiredTempItem")
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals("0 0 0 * * *", schedule.cron)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }
}
