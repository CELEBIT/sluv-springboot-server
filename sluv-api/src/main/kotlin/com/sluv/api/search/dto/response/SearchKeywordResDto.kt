package com.sluv.api.search.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class SearchKeywordResDto(@field:Schema(description = "키워드") var keyword: String? = null) {
    companion object {
        @JvmStatic
        fun from(keyword: String?): SearchKeywordResDto {
            return SearchKeywordResDto(keyword)
        }
    }
}
