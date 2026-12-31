package com.sluv.api.item.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class HotPlaceResDto(@field:Schema(description = "장소명") var placeName: String? = null) {
    companion object {
        @JvmStatic
        fun from(placeName: String?): HotPlaceResDto {
            return HotPlaceResDto(placeName)
        }

    }
}
