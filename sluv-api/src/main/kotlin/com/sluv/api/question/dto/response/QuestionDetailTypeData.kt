package com.sluv.api.question.dto.response

import com.sluv.api.celeb.dto.response.CelebChipResponse
import java.time.LocalDateTime

@JvmRecord
data class QuestionDetailTypeData(
    val celeb: CelebChipResponse?,
    val newCeleb: CelebChipResponse?,
    val voteEndTime: LocalDateTime?,
    val totalVoteNum: Long?,
    val voteStatus: Long?,
    val recommendCategories: List<String?>?,
) {
    override fun toString(): String =
        "QuestionDetailTypeData[celeb=$celeb, newCeleb=$newCeleb, voteEndTime=$voteEndTime, totalVoteNum=$totalVoteNum, voteStatus=$voteStatus, recommendCategories=$recommendCategories]"

    companion object {
        @JvmStatic
        fun empty(): QuestionDetailTypeData {
            return QuestionDetailTypeData(null, null, null, null, null, null)
        }

        @JvmStatic
        fun ofCeleb(celeb: CelebChipResponse?, newCeleb: CelebChipResponse?): QuestionDetailTypeData {
            return QuestionDetailTypeData(celeb, newCeleb, null, null, null, null)
        }

        @JvmStatic
        fun ofVote(voteEndTime: LocalDateTime?, totalVoteNum: Long?, voteStatus: Long?): QuestionDetailTypeData {
            return QuestionDetailTypeData(null, null, voteEndTime, totalVoteNum, voteStatus, null)
        }

        @JvmStatic
        fun fromRecommendCategories(recommendCategories: List<String?>?): QuestionDetailTypeData {
            return QuestionDetailTypeData(null, null, null, null, null, recommendCategories)
        }
    }
}
