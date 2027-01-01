package com.sluv.batch.visit

import com.sluv.domain.visit.service.VisitHistoryDomainService
import com.sluv.infra.counter.visit.VisitCounter
import java.time.LocalDateTime
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class VisitScheduler(
    private val visitHistoryDomainService: VisitHistoryDomainService,
    private val visitCounter: VisitCounter
) {
    private val log = LoggerFactory.getLogger(VisitScheduler::class.java)

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun updateDailyVisitantCount() {
        val now = LocalDateTime.now()
        log.info("Daily Visitant Count Update Time: {}", LocalDateTime.now())
        val visitantCount: Long? = visitCounter.getVisitantCount()

        log.info("Save RecentDailyVisit. Time: {}", LocalDateTime.now())
        visitHistoryDomainService.saveVisitHistory(now.minusDays(1), visitantCount)
        visitCounter.clearVisitantCount()
    }
}
