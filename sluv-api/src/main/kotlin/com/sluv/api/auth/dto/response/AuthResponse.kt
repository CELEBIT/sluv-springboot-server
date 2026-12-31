package com.sluv.api.auth.dto.response

import com.sluv.domain.user.enums.UserStatus
import io.swagger.v3.oas.annotations.media.Schema

data class AuthResponse(
    @field:Schema(description = "유저 엑세스 토큰")
    val token: String? = null,
    @field:Schema(description = "유저 Status")
    val userStatus: UserStatus? = null,
) {
    companion object {
        @JvmStatic
        fun of(token: String?, status: UserStatus?): AuthResponse {
            return AuthResponse(token, status)
        }

    }
}
