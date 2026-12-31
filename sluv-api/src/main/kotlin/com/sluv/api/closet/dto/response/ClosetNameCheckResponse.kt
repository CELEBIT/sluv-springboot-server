package com.sluv.api.closet.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class ClosetNameCheckResponse(
    @field:Schema(description = "Closet의 이름이 중복인지 확인")
    @get:JvmName("getIsDuplicated")
    val isDuplicated: Boolean? = null,
) {
    companion object {
        @JvmStatic
        fun from(checkStatus: Boolean?): ClosetNameCheckResponse {
            return ClosetNameCheckResponse(checkStatus)
        }
    }
}
