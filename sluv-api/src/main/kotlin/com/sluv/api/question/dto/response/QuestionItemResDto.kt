package com.sluv.api.question.dto.response

import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.question.entity.QuestionItem
import io.swagger.v3.oas.annotations.media.Schema

data class QuestionItemResDto(
    @field:Schema(description = "Question Item")
    var item: ItemSimpleDto? = null,
    @field:Schema(description = "Question Item 설명")
    var description: String? = null,
    @field:Schema(description = "투표 수")
    var voteNum: Long? = null,
    @field:Schema(description = "투표 퍼센트")
    var votePercent: Double? = null,
    @field:Schema(description = "대표 여부")
    var representFlag: Boolean? = null,
    @field:Schema(description = "순서")
    var sortOrder: Int? = null,
) {
    companion object {
        @JvmStatic
        fun of(questionItem: QuestionItem, itemSimpleDto: ItemSimpleDto?, voteDataDto: QuestionVoteDataDto?):
            QuestionItemResDto {
            return QuestionItemResDto(
                itemSimpleDto, questionItem.description,
                when {
                    voteDataDto != null -> voteDataDto.voteNum
                    else -> null
                },
                when {
                    voteDataDto != null -> voteDataDto.votePercent
                    else -> null
                },
                questionItem.representFlag, questionItem.sortOrder
            )
        }
    }
}
