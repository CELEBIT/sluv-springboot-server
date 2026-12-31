package com.sluv.api.question.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class QuestionItemReqDto(
    @field:Schema(description = "Question item Id")
    var itemId: Long? = null,
    @field:Schema(description = "Question item 설명")
    var description: String? = null,
    @field:Schema(description = "대표 여부")
    var representFlag: Boolean? = null,
    @field:Schema(description = "Item 순서")
    var sortOrder: Int? = null,
)
