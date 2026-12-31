package com.sluv.api.question.dto.response

import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.entity.QuestionVote
import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class QuestionBuySimpleResDto(
    @field:Schema(description = "Question 종류")
    var qType: String? = null,
    @field:Schema(description = "Question Id")
    var id: Long? = null,
    @field:Schema(description = "Question 제목")
    var title: String? = null,
    @field:Schema(description = "Question 간략 내용")
    var content: String? = null,
    @field:Schema(description = "작성자 정보")
    var user: UserInfoDto? = null,
    @field:Schema(description = "Question 투표 수")
    var voteNum: Long? = null,
    @field:Schema(description = "QuestionBuy 게시글 이미지 URL 리스트")
    var imgList: List<QuestionImgResDto?>? = null,
    @field:Schema(description = "QuestionBuy 게시글 아이템 대표 이미지 URL 리스트")
    var itemImgList: List<QuestionItemResDto?>? = null,
    @field:Schema(description = "QuestionBuy 게시글 투표 마감날짜")
    var voteEndTime: LocalDateTime? = null,
    @field:Schema(description = "Question 투표 상태")
    var voteStatus: Boolean? = null,
    @field:Schema(description = "Question 투표 번호")
    var selectedVoteNum: Long? = null,
    @field:Schema(description = "Question 게시글이 자신의 것인지")
    var hasMine: Boolean? = null,
) {
    companion object {
        @JvmStatic
        fun of(
            user: User?,
            question: Question,
            writer: User?,
            voteNum: Long?,
            imgList: List<QuestionImgResDto?>?,
            itemImgList: List<QuestionItemResDto?>?,
            voteEndTime: LocalDateTime?,
            questionVote: QuestionVote?
        ): QuestionBuySimpleResDto {
            val type = getQuestionType(question)
            val hasMine = isOwnedBy(question, user)

            return QuestionBuySimpleResDto(
                type, question.id, question.title, question.content, UserInfoDto.of(writer),
                voteNum, imgList, itemImgList,
                voteEndTime, questionVote != null, questionVote?.voteSortOrder, hasMine
            )
        }

        private fun getQuestionType(question: Question): String? {
            return when (question) {
                is QuestionBuy -> "Buy"
                is QuestionFind -> "Find"
                is QuestionRecommend -> "Recommend"
                is QuestionHowabout -> "How"
                else -> null
            }
        }

        private fun isOwnedBy(question: Question, user: User?): Boolean {
            if (user == null) return false

            val authorId = question.user.id
            return authorId == user.id
        }
    }
}
