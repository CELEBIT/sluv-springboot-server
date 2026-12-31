package com.sluv.api.comment.dto.request

import com.sluv.domain.comment.enums.CommentReportReason
import io.swagger.v3.oas.annotations.media.Schema

data class CommentReportPostRequest(
    @field:Schema(description = "신고 이유")
    var reason: CommentReportReason? = null,
    @field:Schema(description = "신고 내용")
    var content: String? = null,
)
