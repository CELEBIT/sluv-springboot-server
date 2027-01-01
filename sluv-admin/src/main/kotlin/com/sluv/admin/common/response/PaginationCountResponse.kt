package com.sluv.admin.common.response

import io.swagger.v3.oas.annotations.media.Schema

class PaginationCountResponse<T>(
    hasNext: Boolean? = null, page: Int? = null, content: List<T>? = null,
    @field:Schema(description = "전체 개수")
    val countNum: Long? = null
) : PaginationResponse<T>(hasNext, page, content)
