package com.sluv.api.user.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class UserIdDto(@field:Schema(description = "사용자 Id") var id: Long? = null) {
    companion object {
        @JvmStatic
        fun from(userId: Long?): UserIdDto {
            return UserIdDto(userId)
        }
    }
}
