package com.sluv.api.item.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class PlaceRankReqDto(@field:Schema(description = "발견장소 이름") var placeName: String? = null)
