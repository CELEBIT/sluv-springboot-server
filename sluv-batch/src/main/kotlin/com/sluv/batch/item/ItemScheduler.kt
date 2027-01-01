package com.sluv.batch.item

import com.sluv.domain.item.entity.DayHotItem
import com.sluv.domain.item.entity.EfficientItem
import com.sluv.domain.item.entity.LuxuryItem
import com.sluv.domain.item.entity.WeekHotItem
import com.sluv.domain.item.service.DayHotItemDomainService
import com.sluv.domain.item.service.EfficientItemDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.LuxuryItemDomainService
import com.sluv.domain.item.service.WeekHotItemDomainService
import java.util.Calendar
import java.util.Random
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class ItemScheduler(
    private val luxuryItemDomainService: LuxuryItemDomainService,
    private val efficientItemDomainService: EfficientItemDomainService,
    private val weekHotItemDomainService: WeekHotItemDomainService,
    private val dayHotItemDomainService: DayHotItemDomainService,
    private val itemDomainService: ItemDomainService
) {
    private val log = LoggerFactory.getLogger(ItemScheduler::class.java)

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun updateLuxuryItem() {
        log.info("LuxuryItem Update Time: {}", Calendar.getInstance().time)
        log.info("Delete Old LuxuryItem Data")
        luxuryItemDomainService.deleteAllLuxuryItem()

        log.info("Get LuxuryItem. Time: {}", Calendar.getInstance().time)
        val candidates = itemDomainService.getItemByOverPrice(500000)
        candidates.shuffle(Random())

        log.info("Save LuxuryItem. Time: {}", Calendar.getInstance().time)
        candidates.subList(0, 10).forEach { item ->
            val luxuryItem = LuxuryItem.toEntity(item)
            luxuryItemDomainService.save(luxuryItem)
        }
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun updateEfficientItem() {
        log.info("EfficientItem Update Time: {}", Calendar.getInstance().time)
        log.info("Delete Old EfficientItem Data")
        efficientItemDomainService.deleteAllEfficientItem()

        log.info("Get EfficientItem. Time: {}", Calendar.getInstance().time)
        val candidates = itemDomainService.getItemByUnderPrice(100000)
        candidates.shuffle(Random())

        log.info("Save EfficientItem. Time: {}", Calendar.getInstance().time)
        candidates.subList(0, 10).forEach { item ->
            val efficientItem = EfficientItem.toEntity(item)
            efficientItemDomainService.save(efficientItem)
        }
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * MON")
    fun updateWeekHotItem() {
        log.info("WeekHotItem Update Time: {}", Calendar.getInstance().time)
        log.info("Delete Old WeekHotItem Data")
        weekHotItemDomainService.deleteAllWeekHotItem()

        log.info("Get WeekHotItem. Time: {}", Calendar.getInstance().time)
        val candidates = itemDomainService.getPreviousWeekHotItem()

        log.info("Save WeekHotItem. Time: {}", Calendar.getInstance().time)
        candidates.forEach { item ->
            val weekHotItem = WeekHotItem.toEntity(item)
            weekHotItemDomainService.save(weekHotItem)
        }
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun updateDayHotItem() {
        log.info("DayHotItem Update Time: {}", Calendar.getInstance().time)
        log.info("Delete Old DayHotItem Data")
        dayHotItemDomainService.deleteAllDayHotItem()

        log.info("Get DayHotItem. Time: {}", Calendar.getInstance().time)
        val candidates = itemDomainService.getYesterdayHotItem()

        log.info("Save DayHotItem. Time: {}", Calendar.getInstance().time)
        candidates.forEach { item ->
            val dayHotItem = DayHotItem.toEntity(item)
            dayHotItemDomainService.save(dayHotItem)
        }
    }
}
