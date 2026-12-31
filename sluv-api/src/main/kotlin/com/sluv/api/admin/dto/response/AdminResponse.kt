package com.sluv.api.admin.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class AdminResponse(
    @field:Schema(description = "Admin 이메일")
    var email: String?,
    @field:Schema(description = "Encodeing 된 Admin 비밀번호")
    var encodesPassword: String?,
) {
    companion object {
        @JvmStatic
        fun of(email: String?, encodedPassword: String?): AdminResponse {
            return AdminResponse(email, encodedPassword)
        }

    }
}
