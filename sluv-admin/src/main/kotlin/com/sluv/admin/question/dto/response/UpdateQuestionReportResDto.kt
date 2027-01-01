package com.sluv.admin.question.dto.response

import com.sluv.domain.common.enums.ReportStatus

data class UpdateQuestionReportResDto(
    var reportStatus: ReportStatus? = null,
) {
    companion object {
        fun from(reportStatus: ReportStatus): UpdateQuestionReportResDto = UpdateQuestionReportResDto(reportStatus)
    }
}
