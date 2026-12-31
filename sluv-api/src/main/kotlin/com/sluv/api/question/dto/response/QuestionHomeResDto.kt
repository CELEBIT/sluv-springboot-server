package com.sluv.api.question.dto.response

import com.sluv.domain.question.dto.QuestionImgSimpleDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.user.dto.UserInfoDto
import com.sluv.domain.user.entity.User
import io.swagger.v3.oas.annotations.media.Schema

data class QuestionHomeResDto(
    @field:Schema(description = "Question 종류")
    var qType: String?,
    @field:Schema(description = "Question Id")
    var id: Long?,
    @field:Schema(description = "Question 제목")
    var title: String?,
    @field:Schema(description = "작성자 정보")
    var user: UserInfoDto?,
    @field:Schema(description = "Question 이미지")
    var imgList: List<QuestionImgSimpleDto?>?,
) {
    companion object {
        @JvmStatic
        fun of(question: Question, writer: User?, imgList: List<QuestionImgSimpleDto?>?): QuestionHomeResDto {
            val type = getQuestionType(question)
            val author = UserInfoDto.of(writer)

            return QuestionHomeResDto(type, question.id, question.title, author, imgList)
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

    }
}
