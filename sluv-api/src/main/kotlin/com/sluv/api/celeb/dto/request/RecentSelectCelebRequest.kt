package com.sluv.api.celeb.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class RecentSelectCelebRequest(
    @field:Schema(description = "셀럽의 Id")
    var celebId: Long? = null,
    @field:Schema(description = "뉴셀럽의 Id")
    var newCelebId: Long? = null,
)
