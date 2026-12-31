package com.sluv.api.auth.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class AuthRequest(
    @field:Schema(description = "소셜에서 발급한 AccessToken")
    val accessToken: String? = null,
    @field:Schema(description = "SNS 타입 이름")
    val snsType: String? = null,
    @field:Schema(description = "FCM 토큰")
    val fcm: String? = null,
) {
    // Authentication tokens must not appear in request logs.
    override fun toString(): String = "AuthRequest([REDACTED])"

}
