package com.sluv.admin.item.dto.response

import com.sluv.domain.common.enums.ReportStatus

data class UpdateItemReportResDto(
    var reportStatus: ReportStatus? = null,
) {
    companion object {
        fun from(reportStatus: ReportStatus): UpdateItemReportResDto = UpdateItemReportResDto(reportStatus)
    }
}
