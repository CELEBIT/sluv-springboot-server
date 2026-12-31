package com.sluv.api.item.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class TempItemPostResDto(@field:Schema(description = "TempItem Id") var tempItemId: Long? = null) {
    companion object {
        @JvmStatic
        fun from(tempItemId: Long?): TempItemPostResDto {
            return TempItemPostResDto(tempItemId)
        }

    }
}
