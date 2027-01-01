package com.sluv.admin.question.dto.response

import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.question.entity.QuestionReport
import com.sluv.domain.question.enums.QuestionReportReason
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class QuestionReportDetailDto(
    val reporterId: Long? = null,
    val reporterNickname: String? = null,
    val reportedId: Long? = null,
    val reportedNickname: String? = null,
    val reportId: Long? = null,
    @field:Schema(description = "질문 신고 이유(enums)")
    val reportReason: QuestionReportReason? = null,
    @field:Schema(description = "신고 상세 내용")
    val content: String? = null,
    @field:Schema(description = "신고 접수 상태")
    val reportStatus: ReportStatus? = null,
    @field:Schema(description = "신고된 질문 제목")
    val reportedQuestionTitle: String? = null,
    @field:Schema(description = "신고된 질문 본문")
    val reportedQuestionContent: String? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
) {
    companion object {
        fun from(questionReport: QuestionReport): QuestionReportDetailDto {
            val response = reportFields(questionReport)
            return response.copy(
                createdAt = questionReport.createdAt,
                updatedAt = questionReport.updatedAt,
            )
        }

        private fun reportFields(questionReport: QuestionReport): QuestionReportDetailDto = QuestionReportDetailDto(
            reporterId = questionReport.reporter.id,
            reporterNickname = questionReport.reporter.nickname,
            reportedId = questionReport.question.user.id,
            reportedNickname = questionReport.question.user.nickname,
            reportId = questionReport.id,
            reportReason = questionReport.questionReportReason,
            content = questionReport.content,
            reportStatus = questionReport.reportStatus,
            reportedQuestionTitle = questionReport.question.title,
            reportedQuestionContent = questionReport.question.content,
        )
    }
}
