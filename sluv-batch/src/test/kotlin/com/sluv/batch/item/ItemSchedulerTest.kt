package com.sluv.batch.item

import com.sluv.domain.item.entity.DayHotItem
import com.sluv.domain.item.entity.EfficientItem
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.LuxuryItem
import com.sluv.domain.item.entity.WeekHotItem
import com.sluv.domain.item.service.DayHotItemDomainService
import com.sluv.domain.item.service.EfficientItemDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.LuxuryItemDomainService
import com.sluv.domain.item.service.WeekHotItemDomainService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.transaction.annotation.Transactional

class ItemSchedulerTest {
    private val luxury = mock<LuxuryItemDomainService>()
    private val efficient = mock<EfficientItemDomainService>()
    private val week = mock<WeekHotItemDomainService>()
    private val day = mock<DayHotItemDomainService>()
    private val items = mock<ItemDomainService>()
    private val scheduler = ItemScheduler(luxury, efficient, week, day, items)

    @Test
    fun replacesLuxuryItemsWithTenShuffledCandidates() {
        // given
        val candidates = candidates(12)
        whenever(items.getItemByOverPrice(500000)).thenReturn(candidates)
        // when
        scheduler.updateLuxuryItem()
        // then
        val captured = argumentCaptor<LuxuryItem>()
        val order = inOrder(luxury, items)
        order.verify(luxury).deleteAllLuxuryItem()
        order.verify(items).getItemByOverPrice(500000)
        order.verify(luxury, times(10)).save(captured.capture())
        val selected = captured.allValues.map { it.item }
        assertEquals(10, selected.distinct().size)
        assertTrue(candidates.containsAll(selected))
    }

    @Test
    fun preservesLuxuryFailureBelowTenCandidates() {
        // given
        whenever(items.getItemByOverPrice(500000)).thenReturn(candidates(9))
        // when
        assertThrows(IndexOutOfBoundsException::class.java) { scheduler.updateLuxuryItem() }
        // then
        verify(luxury).deleteAllLuxuryItem()
        verify(luxury, never()).save(any())
    }

    @Test
    fun replacesEfficientItemsWithTenShuffledCandidates() {
        // given
        val candidates = candidates(12)
        whenever(items.getItemByUnderPrice(100000)).thenReturn(candidates)
        // when
        scheduler.updateEfficientItem()
        // then
        val captured = argumentCaptor<EfficientItem>()
        val order = inOrder(efficient, items)
        order.verify(efficient).deleteAllEfficientItem()
        order.verify(items).getItemByUnderPrice(100000)
        order.verify(efficient, times(10)).save(captured.capture())
        val selected = captured.allValues.map { it.item }
        assertEquals(10, selected.distinct().size)
        assertTrue(candidates.containsAll(selected))
    }

    @Test
    fun preservesEfficientFailureBelowTenCandidates() {
        // given
        whenever(items.getItemByUnderPrice(100000)).thenReturn(candidates(9))
        // when
        assertThrows(IndexOutOfBoundsException::class.java) { scheduler.updateEfficientItem() }
        // then
        verify(efficient).deleteAllEfficientItem()
        verify(efficient, never()).save(any())
    }

    @Test
    fun savesWeeklyItemsInQueryOrder() {
        // given
        val candidates = candidates(2)
        whenever(items.getPreviousWeekHotItem()).thenReturn(candidates)
        // when
        scheduler.updateWeekHotItem()
        // then
        val captured = argumentCaptor<WeekHotItem>()
        val order = inOrder(week, items)
        order.verify(week).deleteAllWeekHotItem()
        order.verify(items).getPreviousWeekHotItem()
        order.verify(week, times(2)).save(captured.capture())
        assertEquals(candidates, captured.allValues.map { it.item })
    }

    @Test
    fun savesDailyItemsInQueryOrder() {
        // given
        val candidates = candidates(2)
        whenever(items.getYesterdayHotItem()).thenReturn(candidates)
        // when
        scheduler.updateDayHotItem()
        // then
        val captured = argumentCaptor<DayHotItem>()
        val order = inOrder(day, items)
        order.verify(day).deleteAllDayHotItem()
        order.verify(items).getYesterdayHotItem()
        order.verify(day, times(2)).save(captured.capture())
        assertEquals(candidates, captured.allValues.map { it.item })
    }

    @Test
    fun clearsWeeklyItemsWhenNoCandidatesExist() {
        // given
        whenever(items.getPreviousWeekHotItem()).thenReturn(emptyList())
        // when
        scheduler.updateWeekHotItem()
        // then
        verify(week).deleteAllWeekHotItem()
        verify(week, never()).save(any())
    }

    @Test
    fun clearsDailyItemsWhenNoCandidatesExist() {
        // given
        whenever(items.getYesterdayHotItem()).thenReturn(emptyList())
        // when
        scheduler.updateDayHotItem()
        // then
        verify(day).deleteAllDayHotItem()
        verify(day, never()).save(any())
    }

    @ParameterizedTest
    @CsvSource(
        value = [
            "updateLuxuryItem|0 0 0 * * *", "updateEfficientItem|0 0 0 * * *",
            "updateWeekHotItem|0 0 0 * * MON", "updateDayHotItem|0 0 0 * * *",
        ],
        delimiter = '|',
    )
    fun keepsSchedulesAndTransactions(name: String, cron: String) {
        // given
        val method = ItemScheduler::class.java.getMethod(name)
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals(cron, schedule.cron)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }

    private fun candidates(count: Int): MutableList<Item> =
        MutableList(count) { index -> Item.builder().id(index.toLong()).build() }
}
