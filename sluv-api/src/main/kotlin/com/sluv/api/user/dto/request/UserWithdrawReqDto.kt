package com.sluv.api.user.dto.request

import com.sluv.domain.user.enums.UserWithdrawReason
import io.swagger.v3.oas.annotations.media.Schema

data class UserWithdrawReqDto(
    @field:Schema(description = "탈퇴 이유")
    var reason: UserWithdrawReason? = null,
    @field:Schema(description = "탈퇴 내용")
    var content: String? = null,
)
