package com.sluv.batch.visit

import com.sluv.domain.visit.service.VisitHistoryDomainService
import com.sluv.infra.counter.visit.VisitCounter
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.isNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.transaction.annotation.Transactional

class VisitSchedulerTest {
    private val history = mock<VisitHistoryDomainService>()
    private val counter = mock<VisitCounter>()
    private val scheduler = VisitScheduler(history, counter)

    @Test
    fun savesPreviousDayBeforeClearingTheCounter() {
        // given
        whenever(counter.getVisitantCount()).thenReturn(42L)
        val before = LocalDateTime.now()
        // when
        scheduler.updateDailyVisitantCount()
        val after = LocalDateTime.now()
        // then
        val date = argumentCaptor<LocalDateTime>()
        val order = inOrder(counter, history)
        order.verify(counter).getVisitantCount()
        order.verify(history).saveVisitHistory(date.capture(), eq(42L))
        order.verify(counter).clearVisitantCount()
        assertFalse(date.firstValue.isBefore(before.minusDays(1)))
        assertFalse(date.firstValue.isAfter(after.minusDays(1)))
    }

    @Test
    fun savesZeroVisits() {
        // given
        whenever(counter.getVisitantCount()).thenReturn(0L)
        // when
        scheduler.updateDailyVisitantCount()
        // then
        verify(history).saveVisitHistory(any(), eq(0L))
        verify(counter).clearVisitantCount()
    }

    @Test
    fun passesAnAbsentCountWithoutReplacingIt() {
        // given
        whenever(counter.getVisitantCount()).thenReturn(null)
        // when
        scheduler.updateDailyVisitantCount()
        // then
        verify(history).saveVisitHistory(any(), isNull())
        verify(counter).clearVisitantCount()
    }

    @Test
    fun doesNotClearTheCounterWhenSavingFails() {
        // given
        val failure = IllegalStateException("save failed")
        whenever(counter.getVisitantCount()).thenReturn(42L)
        doThrow(failure).whenever(history).saveVisitHistory(any(), eq(42L))
        // when
        val actual = assertThrows(IllegalStateException::class.java) { scheduler.updateDailyVisitantCount() }
        // then
        assertSame(failure, actual)
        verify(counter, never()).clearVisitantCount()
    }

    @Test
    fun keepsMidnightScheduleAndTransaction() {
        // given
        val method = VisitScheduler::class.java.getMethod("updateDailyVisitantCount")
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals("0 0 0 * * *", schedule.cron)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }
}
