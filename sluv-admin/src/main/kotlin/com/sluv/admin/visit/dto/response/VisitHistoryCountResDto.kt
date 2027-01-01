package com.sluv.admin.visit.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.math.RoundingMode

data class VisitHistoryCountResDto(
    @field:Schema(description = "동일시간 대비 어제와 비교하여 접속자수 증감비율")
    var percent: Double? = null,
    @field:Schema(description = "오늘 누적 접속자 수")
    var todayCount: Long? = null,
    @field:Schema(description = "오늘을 기준으로 10일간 일일 누적 접속자 수 그래프")
    var countGraph: List<Long?>? = null,
    @field:Schema(description = "오늘을 기준으로 10일간 날짜")
    var dates: List<String?>? = null,
) {
    companion object {
        fun of(todayCount: Long?, yesterdayCount: Long?, countGraph: List<Long?>?, dates: List<String?>?):
            VisitHistoryCountResDto =
            VisitHistoryCountResDto(percent(yesterdayCount, todayCount), todayCount, countGraph, dates)

        private fun percent(recent: Long?, total: Long?): Double {
            if (total == 0L) return 0.0
            val recentCount = recent ?: throw NullPointerException()
            val totalCount = total ?: throw NullPointerException()
            return BigDecimal.valueOf((recentCount - totalCount).toDouble() / totalCount * 100)
                .setScale(2, RoundingMode.HALF_UP).toDouble()
        }
    }
}
