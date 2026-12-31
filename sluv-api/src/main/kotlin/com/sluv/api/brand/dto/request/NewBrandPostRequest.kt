package com.sluv.api.brand.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class NewBrandPostRequest(@field:Schema(description = "새로 등록할 브랜드의 이름") val newBrandName: String? = null)
