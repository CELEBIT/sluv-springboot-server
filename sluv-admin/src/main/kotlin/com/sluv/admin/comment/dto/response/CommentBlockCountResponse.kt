package com.sluv.admin.comment.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.math.RoundingMode

data class CommentBlockCountResponse(
    @field:Schema(description = "오늘 기준으로 한달전 대비 증가 비율")
    var percent: Double? = null,
    @field:Schema(description = "총 Block 댓글 수")
    var totalCount: Long? = null,
    @field:Schema(description = "이번주 기준으로 10주간 가입자 수 그래프")
    var countGraph: List<Long?>? = null,
) {
    companion object {
        fun of(totalCount: Long?, recentMonthCount: Long?, countGraph: List<Long?>?): CommentBlockCountResponse =
            CommentBlockCountResponse(percent(recentMonthCount, totalCount), totalCount, countGraph)

        private fun percent(recent: Long?, total: Long?): Double {
            if (total == 0L) return 0.0
            val recentCount = recent ?: throw NullPointerException()
            val totalCount = total ?: throw NullPointerException()
            return BigDecimal.valueOf(recentCount.toDouble() / totalCount * 100)
                .setScale(2, RoundingMode.HALF_UP).toDouble()
        }
    }
}
