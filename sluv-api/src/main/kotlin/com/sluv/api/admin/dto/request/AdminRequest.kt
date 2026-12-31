package com.sluv.api.admin.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class AdminRequest(
    @field:Schema(description = "Admin 이메일")
    var email: String? = null,
    @field:Schema(description = "Admin 비밀번호")
    var password: String? = null,
)
