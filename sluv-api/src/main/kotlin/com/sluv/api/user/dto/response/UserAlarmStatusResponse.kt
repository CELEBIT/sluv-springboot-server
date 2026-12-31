package com.sluv.api.user.dto.response

import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema

data class UserAlarmStatusResponse(@field:Schema(description = "알람 수신동의 상태") val alarmStatus: Boolean? = null) {
    companion object {
        @JvmStatic
        fun from(user: User): UserAlarmStatusResponse {
            return UserAlarmStatusResponse(user.alarmStatus)
        }

    }
}
