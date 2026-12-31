package com.sluv.api.alarm.dto.response

data class AlarmCheckResponse(@get:JvmName("getIsAllRead") val isAllRead: Boolean? = null) {
    companion object {
        @JvmStatic
        fun from(isAllRead: Boolean?): AlarmCheckResponse {
            return AlarmCheckResponse(isAllRead)
        }

    }
}
