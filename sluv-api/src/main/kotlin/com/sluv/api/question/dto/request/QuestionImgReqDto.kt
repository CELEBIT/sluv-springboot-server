package com.sluv.api.question.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class QuestionImgReqDto(
    @field:Schema(description = "Question img Url")
    var imgUrl: String? = null,
    @field:Schema(description = "Question img 설명")
    var description: String? = null,
    @field:Schema(description = "대표 여부")
    var representFlag: Boolean? = null,
    @field:Schema(description = "Img 순서")
    var sortOrder: Int? = null,
)
