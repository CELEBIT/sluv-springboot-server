package com.sluv.api.question.dto.request

import io.swagger.v3.oas.annotations.media.Schema

data class QuestionFindPostReqDto(
    @field:Schema(description = "Question Id (생성: null, 수정: <해당Id>")
    var id: Long? = null,
    @field:Schema(description = "Celeb Id")
    var celebId: Long? = null,
    @field:Schema(description = "NewCeleb Id")
    var newCelebId: Long? = null,
    @field:Schema(description = "Question 제목")
    var title: String? = null,
    @field:Schema(description = "Question 내용")
    var content: String? = null,
    @field:Schema(description = "Question img list")
    var imgList: List<QuestionImgReqDto?>? = null,
    @field:Schema(description = "Question item list")
    var itemList: List<QuestionItemReqDto?>? = null,
)
