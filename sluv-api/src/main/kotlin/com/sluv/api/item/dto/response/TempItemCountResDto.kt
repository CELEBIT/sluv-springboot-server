package com.sluv.api.item.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class TempItemCountResDto(@field:Schema(description = "tempItem의 개수") var tempItemCount: Long? = null) {
    companion object {
        @JvmStatic
        fun from(count: Long?): TempItemCountResDto {
            return TempItemCountResDto(count)
        }

    }
}
