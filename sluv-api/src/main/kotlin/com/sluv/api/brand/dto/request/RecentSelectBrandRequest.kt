package com.sluv.api.brand.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class RecentSelectBrandRequest(
    @field:Schema(description = "브랜드 Id")
    val brandId: Long? = null,
    @field:Schema(description = "뉴브랜드 Id")
    val newBrandId: Long? = null,
)
