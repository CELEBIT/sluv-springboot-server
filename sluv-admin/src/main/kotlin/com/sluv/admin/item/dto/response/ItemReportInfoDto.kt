package com.sluv.admin.item.dto.response

import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.item.entity.ItemReport
import com.sluv.domain.item.enums.ItemReportReason
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class ItemReportInfoDto(
    val reporterId: Long? = null,
    val reporterNickname: String? = null,
    val reportedId: Long? = null,
    val reportedNickname: String? = null,
    val reportId: Long? = null,
    @field:Schema(description = "아이템 신고 이유(enums)")
    val reportReason: ItemReportReason? = null,
    @field:Schema(description = "신고 상세 내용")
    val content: String? = null,
    @field:Schema(description = "신고 접수 상태")
    val reportStatus: ReportStatus? = null,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null,
) {
    companion object {
        fun from(itemReport: ItemReport): ItemReportInfoDto = ItemReportInfoDto(
            reporterId = itemReport.reporter.id,
            reporterNickname = itemReport.reporter.nickname,
            reportedId = itemReport.item.user.id,
            reportedNickname = itemReport.item.user.nickname,
            reportId = itemReport.id,
            reportReason = itemReport.itemReportReason,
            content = itemReport.content,
            reportStatus = itemReport.reportStatus,
            createdAt = itemReport.createdAt,
            updatedAt = itemReport.updatedAt,
        )
    }
}
