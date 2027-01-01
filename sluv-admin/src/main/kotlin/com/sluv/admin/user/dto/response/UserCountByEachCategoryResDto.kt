package com.sluv.admin.user.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class UserCountByEachCategoryResDto(
    var category: String? = null,
    @field:Schema(description = "카테고리에 해당하는 유저의 수")
    var count: Long? = null,
    var percent: Double? = null,
)
