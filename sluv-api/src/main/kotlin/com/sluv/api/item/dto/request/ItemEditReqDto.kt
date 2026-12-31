package com.sluv.api.item.dto.request

import com.sluv.domain.item.enums.ItemEditReqReason
import io.swagger.v3.oas.annotations.media.Schema

data class ItemEditReqDto(
    @field:Schema(description = "수정요청 이유")
    var reason: ItemEditReqReason? = null,
    @field:Schema(description = "수정요청 내용")
    var content: String? = null,
)
