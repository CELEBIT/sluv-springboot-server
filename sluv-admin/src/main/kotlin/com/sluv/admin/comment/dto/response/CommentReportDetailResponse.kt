package com.sluv.admin.comment.dto.response

import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.entity.CommentReport
import com.sluv.domain.comment.enums.CommentReportReason
import com.sluv.domain.common.enums.ReportStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class CommentReportDetailResponse(
    val reporterId: Long? = null,
    val reporterNickname: String? = null,
    val reportedId: Long? = null,
    val reportedNickname: String? = null,
    val reportId: Long? = null,
    val reportReason: CommentReportReason? = null,
    @field:Schema(description = "신고 상세 내용")
    val content: String? = null,
    @field:Schema(description = "신고 접수 상태")
    val reportStatus: ReportStatus? = null,
    @field:Schema(description = "신고 당한 원본 댓글 내용")
    val reportedCommentContent: String? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
) {
    companion object {
        fun of(commentReport: CommentReport, comment: Comment):
            CommentReportDetailResponse = CommentReportDetailResponse(
            reportId = commentReport.id,
            reporterId = commentReport.reporter.id,
            reporterNickname = commentReport.reporter.nickname,
            reportedId = comment.user.id,
            reportedNickname = comment.user.nickname,
            reportReason = commentReport.commentReportReason,
            content = commentReport.content,
            reportStatus = commentReport.reportStatus,
            reportedCommentContent = comment.content,
            createdAt = commentReport.createdAt,
            updatedAt = commentReport.updatedAt,
        )
    }
}
