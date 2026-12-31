package com.sluv.api.user.dto.internal

import com.sluv.domain.question.dto.QuestionImgSimpleDto

internal data class RecentQuestionMedia(
    val images: List<QuestionImgSimpleDto>?,
    val itemImages: List<QuestionImgSimpleDto>?,
    val categories: List<String?>?
)
