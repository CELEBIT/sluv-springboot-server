package com.sluv.admin.user.dto.response

import com.sluv.domain.common.enums.ReportStatus

data class UpdateUserReportResDto(
    var reportStatus: ReportStatus? = null,
) {
    companion object {
        fun from(reportStatus: ReportStatus): UpdateUserReportResDto = UpdateUserReportResDto(reportStatus)
    }
}
