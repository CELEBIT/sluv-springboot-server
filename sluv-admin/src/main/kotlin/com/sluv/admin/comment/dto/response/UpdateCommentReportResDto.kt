package com.sluv.admin.comment.dto.response

import com.sluv.domain.common.enums.ReportStatus

data class UpdateCommentReportResDto(
    var reportStatus: ReportStatus? = null,
) {
    companion object {
        fun from(reportStatus: ReportStatus): UpdateCommentReportResDto = UpdateCommentReportResDto(reportStatus)
    }
}
