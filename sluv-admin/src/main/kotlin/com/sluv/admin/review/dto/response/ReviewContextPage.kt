package com.sluv.admin.review.dto.response

data class ReviewContextPage(
    val content: List<ReviewSource>,
    val page: Int,
    val hasNext: Boolean,
    val totalElements: Long,
    val notice: String?,
)
