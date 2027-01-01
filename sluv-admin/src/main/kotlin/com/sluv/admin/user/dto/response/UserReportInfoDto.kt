package com.sluv.admin.user.dto.response

import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.user.entity.UserReport
import com.sluv.domain.user.enums.UserReportReason
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class UserReportInfoDto(
    val reporterId: Long? = null,
    val reporterNickname: String? = null,
    val reportedId: Long? = null,
    val reportedNickname: String? = null,
    val reportId: Long? = null,
    @field:Schema(description = "유저 신고 이유(enums)")
    val reportReason: UserReportReason? = null,
    @field:Schema(description = "신고 상세 내용")
    val content: String? = null,
    @field:Schema(description = "신고 접수 상태")
    val reportStatus: ReportStatus? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
) {
    companion object {
        fun from(userReport: UserReport): UserReportInfoDto = UserReportInfoDto(
            reportId = userReport.id,
            reporterId = userReport.reporter.id,
            reporterNickname = userReport.reporter.nickname,
            reportedId = userReport.reported.id,
            reportedNickname = userReport.reported.nickname,
            reportReason = userReport.userReportReason,
            content = userReport.content,
            reportStatus = userReport.reportStatus,
            createdAt = userReport.createdAt,
            updatedAt = userReport.updatedAt,
        )
    }
}
