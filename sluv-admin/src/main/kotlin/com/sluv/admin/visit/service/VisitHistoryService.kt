package com.sluv.admin.visit.service

import com.sluv.admin.visit.dto.response.VisitHistoryCountResDto
import com.sluv.domain.visit.entity.DailyVisit
import com.sluv.domain.visit.service.DailyVisitDomainService
import com.sluv.domain.visit.service.VisitHistoryDomainService
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.springframework.stereotype.Service

@Service
class VisitHistoryService(
    private val visitHistoryDomainService: VisitHistoryDomainService,
    private val dailyVisitDomainService: DailyVisitDomainService
) {
    fun getVisitHistoryCount(): VisitHistoryCountResDto {
        val histories = visitHistoryDomainService.getVisitHistoryFor10Days()
        val visits = dailyVisitDomainService.findAll()
        val now = LocalDateTime.now()
        val todayCount = dayCount(now, visits)
        val yesterdayCount = dayCount(now.minusDays(1), visits)
        val graph = histories.mapTo(mutableListOf()) { it.visitCount }
        graph.add(todayCount)
        return VisitHistoryCountResDto.of(todayCount, yesterdayCount, graph, dates())
    }

    private fun dates(): List<String> {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val dates = (0..10).mapTo(mutableListOf()) { today.minusDays(it.toLong()).format(formatter) }
        dates.reverse()
        return dates
    }

    private fun dayCount(now: LocalDateTime, visits: List<DailyVisit>): Long =
        visits.count { it.createdAt.dayOfMonth == now.dayOfMonth }.toLong()
}
