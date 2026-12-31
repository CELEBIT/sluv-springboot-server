package com.sluv.api.common.response

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyOrder
import io.swagger.v3.oas.annotations.media.Schema

@JsonPropertyOrder("isSuccess", "code", "message")
open class SuccessResponse {
    @get:JvmName("getIsSuccess")
    @get:JsonProperty("isSuccess")
    val isSuccess: Boolean? = true

    @field:Schema(defaultValue = "요청성공.")
    val message: String = "요청성공."

    @field:Schema(defaultValue = "1000")
    val code: Int = 1000

    companion object {
        @JvmStatic
        fun create(): SuccessResponse {
            return SuccessResponse()
        }
    }
}
