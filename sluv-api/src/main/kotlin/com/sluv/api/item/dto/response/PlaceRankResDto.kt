package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.PlaceRank
import io.swagger.v3.oas.annotations.media.Schema

data class PlaceRankResDto(@field:Schema(description = "입력한 장소 이름") var placeName: String? = null) {
    companion object {
        @JvmStatic
        fun from(placeRank: PlaceRank): PlaceRankResDto {
            return PlaceRankResDto(placeRank.place)
        }

    }
}
