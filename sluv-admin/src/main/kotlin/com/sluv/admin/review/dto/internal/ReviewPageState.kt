package com.sluv.admin.review.dto.internal

import com.sluv.admin.review.dto.response.ReviewSource

internal data class ReviewPageState(
    var skip: Long,
    var total: Long = 0,
    val content: MutableList<ReviewSource> = mutableListOf(),
)
