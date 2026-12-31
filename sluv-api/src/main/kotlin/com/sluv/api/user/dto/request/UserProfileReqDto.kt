package com.sluv.api.user.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Size

data class UserProfileReqDto(
    @field:Schema(description = "User의 Profile Img Url")
    var imgUrl: String? = null,
    @field:Schema(description = "User의 NickName")
    @field:Size(max = 30)
    var nickName: String? = null,
)
