package com.sluv.api.search.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class SearchItemCountResDto(@field:Schema(description = "조건에 맞는 아이템의 개수") var itemCount: Long? = null) {
    companion object {
        @JvmStatic
        fun from(itemCount: Long?): SearchItemCountResDto {
            return SearchItemCountResDto(itemCount)
        }
    }
}
