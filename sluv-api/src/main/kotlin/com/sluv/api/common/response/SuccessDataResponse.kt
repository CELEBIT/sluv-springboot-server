package com.sluv.api.common.response

import com.fasterxml.jackson.annotation.JsonPropertyOrder

@JsonPropertyOrder("isSuccess", "code", "message", "result")
class SuccessDataResponse<T>(val result: T? = null) : SuccessResponse() {
    companion object {
        @JvmStatic
        fun <T> from(result: T?): SuccessDataResponse<T> {
            return SuccessDataResponse(result)
        }
    }
}
