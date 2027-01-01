package com.sluv.admin.review.dto.response

import java.time.LocalDateTime

data class ReviewSource(
    val type: String?, val id: Long?, val title: String?, val content: String?,
    val authorId: Long?, val authorName: String?, val status: String?, val createdAt: LocalDateTime?,
    val images: List<String?>?, val metadata: Map<String, String?>?, val links: List<SourceLink>?,
    val highlightedCommentId: Long? = null, val highlightedComment: String? = null,
    val commentAuthor: String? = null, val parentComment: String? = null,
)
