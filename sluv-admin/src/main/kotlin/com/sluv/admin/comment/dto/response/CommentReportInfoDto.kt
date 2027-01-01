package com.sluv.admin.comment.dto.response

import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.entity.CommentReport
import com.sluv.domain.comment.enums.CommentReportReason
import com.sluv.domain.common.enums.ReportStatus
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class CommentReportInfoDto(
    val reporterId: Long? = null,
    val reporterNickname: String? = null,
    val reportedId: Long? = null,
    val reportedNickname: String? = null,
    val reportId: Long? = null,
    @field:Schema(description = "댓글 신고 이유(enums)")
    val reportReason: CommentReportReason? = null,
    @field:Schema(description = "신고 상세 내용")
    val content: String? = null,
    @field:Schema(description = "신고 접수 상태")
    val reportStatus: ReportStatus? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
) {
    companion object {
        fun of(commentReport: CommentReport, comment: Comment): CommentReportInfoDto = CommentReportInfoDto(
            reporterId = commentReport.reporter.id,
            reporterNickname = commentReport.reporter.nickname,
            reportedId = comment.user.id,
            reportedNickname = comment.user.nickname,
            reportId = commentReport.id,
            reportReason = commentReport.commentReportReason,
            content = commentReport.content,
            reportStatus = commentReport.reportStatus,
            createdAt = commentReport.createdAt,
            updatedAt = commentReport.updatedAt,
        )
    }
}
