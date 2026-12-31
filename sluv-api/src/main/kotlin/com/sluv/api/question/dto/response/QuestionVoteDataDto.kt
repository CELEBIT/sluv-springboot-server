package com.sluv.api.question.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class QuestionVoteDataDto(
    @field:Schema(description = "투표 수")
    var voteNum: Long?,
    @field:Schema(description = "투표 퍼센트")
    var votePercent: Double?,
) {
    companion object {
        @JvmStatic
        fun of(voteNum: Long?, votePercent: Double?): QuestionVoteDataDto {
            return QuestionVoteDataDto(voteNum, votePercent)
        }
    }
}
