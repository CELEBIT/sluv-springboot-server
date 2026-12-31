package com.sluv.api.closet.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class ClosetItemSelectRequest(
    @field:Schema(description = "Closet에서 선택한 Item Id List")
    val itemList: List<Long?>? = null,
)
