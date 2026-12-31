package com.sluv.api.search.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class RecentSearchChipResDto(@field:Schema(description = "최근 검색어 키워드") var keyword: String? = null) {
    companion object {
        @JvmStatic
        fun from(keyword: String?): RecentSearchChipResDto {
            return RecentSearchChipResDto(keyword)
        }
    }
}
