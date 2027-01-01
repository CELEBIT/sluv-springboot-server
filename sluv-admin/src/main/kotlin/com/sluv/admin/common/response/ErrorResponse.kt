package com.sluv.admin.common.response

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonPropertyOrder
import com.sluv.common.exception.ErrorCode

@JsonPropertyOrder("isSuccess", "code", "message")
class ErrorResponse private constructor(
    @get:JvmName("getIsSuccess")
    @get:JsonProperty("isSuccess")
    val isSuccess: Boolean?,
    val code: Int,
    val message: String?
) {
    constructor() : this(null, 0, null)

    constructor(code: Int, message: String?) : this(false, code, message)

    constructor(errorCode: ErrorCode) : this(false, errorCode.code, errorCode.message)
}
