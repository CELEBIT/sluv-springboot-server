package com.sluv.api.question.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class QuestionBuyPostReqDto(
    @field:Schema(description = "Question Id (생성: null, 수정: <해당Id>")
    var id: Long? = null,
    @field:Schema(description = "Question 제목")
    var title: String? = null,
    @field:Schema(description = "Question img list")
    var imgList: List<QuestionImgReqDto?>? = null,
    @field:Schema(description = "Question item list")
    var itemList: List<QuestionItemReqDto?>? = null,
    @field:Schema(description = "Question 투표 종료 시간")
    var voteEndTime: LocalDateTime? = null,
)
