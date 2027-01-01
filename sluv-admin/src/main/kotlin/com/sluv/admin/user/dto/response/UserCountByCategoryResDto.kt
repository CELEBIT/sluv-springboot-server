package com.sluv.admin.user.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Collections

data class UserCountByCategoryResDto(
    @field:Schema(description = "각 카테고리의 통계")
    var eachCategory: List<UserCountByEachCategoryResDto>? = null,
    @field:Schema(description = "전체 유저의 수")
    var totalCount: Long? = null,
) {
    companion object {
        fun <T> of(countByCategory: Map<T, Long?>, totalCount: Long?): UserCountByCategoryResDto {
            val categories = countByCategory.entries.map { entry ->
                val category = entry.key ?: throw NullPointerException()
                val percent = percent(entry.value, totalCount)
                UserCountByEachCategoryResDto(category.toString(), entry.value, percent)
            }
            return UserCountByCategoryResDto(Collections.unmodifiableList(categories), totalCount)
        }

        private fun percent(recent: Long?, total: Long?): Double {
            if (total == 0L) return 0.0
            val recentCount = recent ?: throw NullPointerException()
            val totalCount = total ?: throw NullPointerException()
            return BigDecimal.valueOf(recentCount.toDouble() / totalCount * 100)
                .setScale(2, RoundingMode.HALF_UP).toDouble()
        }
    }
}
