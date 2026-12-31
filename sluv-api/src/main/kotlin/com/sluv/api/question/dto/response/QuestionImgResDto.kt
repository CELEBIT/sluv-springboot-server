package com.sluv.api.question.dto.response

import com.sluv.domain.question.entity.QuestionImg
import io.swagger.v3.oas.annotations.media.Schema

data class QuestionImgResDto(
    @field:Schema(description = "Question Img URL")
    var imgUrl: String? = null,
    @field:Schema(description = "Question Img 설명")
    var description: String? = null,
    @field:Schema(description = "투표 수")
    var voteNum: Long? = null,
    @field:Schema(description = "투표 퍼센트")
    var votePercent: Double? = null,
    @field:Schema(description = "대표여부")
    var representFlag: Boolean? = null,
    @field:Schema(description = "순서")
    var sortOrder: Int? = null,
) {
    companion object {
        @JvmStatic
        fun of(questionImg: QuestionImg, voteDataDto: QuestionVoteDataDto?): QuestionImgResDto {
            return QuestionImgResDto(
                questionImg.imgUrl, questionImg.description,
                when {
                    voteDataDto != null -> voteDataDto.voteNum
                    else -> null
                },
                when {
                    voteDataDto != null -> voteDataDto.votePercent
                    else -> null
                },
                questionImg.representFlag, questionImg.sortOrder
            )
        }
    }
}
