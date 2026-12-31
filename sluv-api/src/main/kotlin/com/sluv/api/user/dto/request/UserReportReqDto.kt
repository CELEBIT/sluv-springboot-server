package com.sluv.api.user.dto.request

import com.sluv.domain.user.enums.UserReportReason
import io.swagger.v3.oas.annotations.media.Schema

data class UserReportReqDto(
    @field:Schema(description = "신고 이유")
    var reason: UserReportReason? = null,
    @field:Schema(description = "신고 내용")
    var content: String? = null,
)
