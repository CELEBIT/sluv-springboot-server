package com.sluv.batch.search

import com.sluv.domain.search.entity.SearchRank
import com.sluv.domain.search.service.SearchDataDomainService
import com.sluv.domain.search.service.SearchRankDomainService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.transaction.annotation.Transactional

class SearchSchedulerTest {
    private val data = mock<SearchDataDomainService>()
    private val rank = mock<SearchRankDomainService>()
    private val scheduler = SearchScheduler(data, rank)

    @Test
    fun deletesLoadsAndSavesRankingsInOrder() {
        // given
        val rankings = listOf(SearchRank.of(7L, "first"), SearchRank.of(3L, "second"))
        whenever(data.getTopData()).thenReturn(rankings)
        // when
        scheduler.updateSearchRank()
        // then
        val order = inOrder(data, rank)
        order.verify(rank).deleteAllSearchRank()
        order.verify(data).getTopData()
        order.verify(rank).saveAllSearchRank(rankings)
    }

    @Test
    fun savesAnEmptyRankingWithoutSkippingDeletion() {
        // given
        val rankings = emptyList<SearchRank>()
        whenever(data.getTopData()).thenReturn(rankings)
        // when
        scheduler.updateSearchRank()
        // then
        verify(rank).deleteAllSearchRank()
        verify(rank).saveAllSearchRank(rankings)
    }

    @Test
    fun doesNotSaveAfterQueryFailure() {
        // given
        val failure = IllegalStateException("query failed")
        whenever(data.getTopData()).thenThrow(failure)
        // when
        val actual = assertThrows(IllegalStateException::class.java) { scheduler.updateSearchRank() }
        // then
        assertSame(failure, actual)
        verify(rank).deleteAllSearchRank()
        verify(rank, never()).saveAllSearchRank(any())
    }

    @Test
    fun keepsSeventeenOclockScheduleAndTransaction() {
        // given
        val method = SearchScheduler::class.java.getMethod("updateSearchRank")
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals("0 0 17 * * *", schedule.cron)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }
}
