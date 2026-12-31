package com.sluv.api.auth.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class AutoLoginRequest(@field:Schema(description = "FCM 토큰") val fcm: String? = null) {
    // Authentication tokens must not appear in request logs.
    override fun toString(): String = "AutoLoginRequest([REDACTED])"

}
