package com.sluv.api.admin.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class AdminUserTokenResponse(@field:Schema(description = "유저 엑세스 토큰") var token: String? = null) {
    companion object {
        @JvmStatic
        fun from(token: String?): AdminUserTokenResponse {
            return AdminUserTokenResponse(token)
        }

    }
}
