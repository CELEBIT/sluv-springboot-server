package com.sluv.api.admin.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class AdminUserTokenRequest(
    @field:Schema(description = "Admin 이메일")
    var email: String? = null,
    @field:Schema(description = "Admin 비밀번호")
    var password: String? = null,
    @field:Schema(description = "토큰을 얻을 유저의 Id")
    var userId: Long? = null,
)
