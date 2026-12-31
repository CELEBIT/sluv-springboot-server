package com.sluv.api.auth.dto.response

import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import io.swagger.v3.oas.annotations.media.Schema

data class AutoLoginResponse(
    @field:Schema(description = "유저 Status")
    var userStatus: UserStatus? = null,
    @field:Schema(description = "유저 FCM")
    var fcm: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(user: User): AutoLoginResponse {
            return AutoLoginResponse(user.userStatus, user.fcmToken)
        }

    }
}
