package com.sluv.api.item.dto.request

import com.sluv.domain.item.enums.ItemReportReason
import io.swagger.v3.oas.annotations.media.Schema

data class ItemReportReqDto(
    @field:Schema(description = "신고 이유")
    var reason: ItemReportReason? = null,
    @field:Schema(description = "신고 내용")
    var content: String? = null,
)
