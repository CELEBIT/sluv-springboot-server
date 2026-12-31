package com.sluv.api.question.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class QuestionPostResDto(@field:Schema(description = "생성된 Question의 Id") var id: Long? = null) {
    companion object {
        @JvmStatic
        fun from(questionId: Long?): QuestionPostResDto {
            return QuestionPostResDto(questionId)
        }
    }
}
