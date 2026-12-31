package com.sluv.api.question.dto.internal

import com.sluv.api.question.dto.response.QuestionDetailTypeData
import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.user.entity.User

internal data class QuestionDetailContext(
    val question: Question,
    val viewer: User?,
    val type: String?,
    val writer: User?,
    val images: List<QuestionImgResDto>,
    val items: List<QuestionItemResDto>,
    val likeCount: Long?,
    val commentCount: Long?,
    val hasLike: Boolean,
    val typeData: QuestionDetailTypeData
)
