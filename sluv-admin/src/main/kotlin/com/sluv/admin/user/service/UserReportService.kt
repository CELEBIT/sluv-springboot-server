package com.sluv.admin.user.service

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.common.service.ReportProcessingService
import com.sluv.admin.user.dto.response.UpdateUserReportResDto
import com.sluv.admin.user.dto.response.UserReportInfoDto
import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.user.exception.InvalidReportStatusException
import com.sluv.domain.user.service.UserReportDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service

@Transactional
class UserReportService(
    private val userReportDomainService: UserReportDomainService,
    private val reportProcessingService: ReportProcessingService
) {
    @Transactional(readOnly = true)
    fun getAllUserReport(pageable: Pageable, reportStatus: ReportStatus?): PaginationResponse<UserReportInfoDto> {
        val reportPage = userReportDomainService.getAllUserReport(pageable, reportStatus)
        val content = reportPage.asSequence().map { UserReportInfoDto.from(it) }.toUnmodifiableList()
        return PaginationResponse.of(reportPage, content)
    }

    fun updateUserReportStatus(userReportId: Long?, reportStatus: ReportStatus?): UpdateUserReportResDto {
        if (reportStatus == ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val userReport = userReportDomainService.findById(userReportId)
        
        if (userReport.reportStatus != ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val reportedUser = userReport.reported
        val reporterUser = userReport.reporter
        
        userReport.changeUserReportStatus(reportStatus)
        reportProcessingService.processReport(reportedUser, reporterUser, userReport.content, reportStatus)
        
        return UpdateUserReportResDto.from(userReport.reportStatus)
    }
}
