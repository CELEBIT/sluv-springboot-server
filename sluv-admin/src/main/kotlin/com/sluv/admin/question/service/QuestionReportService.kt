package com.sluv.admin.question.service

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.common.service.ReportProcessingService
import com.sluv.admin.question.dto.response.QuestionReportDetailDto
import com.sluv.admin.question.dto.response.QuestionReportInfoDto
import com.sluv.admin.question.dto.response.UpdateQuestionReportResDto
import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.question.service.QuestionReportDomainService
import com.sluv.domain.user.exception.InvalidReportStatusException
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service

@Transactional
class QuestionReportService(
    private val questionReportDomainService: QuestionReportDomainService,
    private val reportProcessingService: ReportProcessingService
) {
    @Transactional(readOnly = true)
    fun getAllQuestionReport(pageable: Pageable, reportStatus: ReportStatus?):
        PaginationResponse<QuestionReportInfoDto> {
        val questionReportPage = questionReportDomainService.getAllQuestionReport(pageable, reportStatus)
        val content = questionReportPage.content.asSequence()
        .map { QuestionReportInfoDto.from(it) }
        .toUnmodifiableList()
        return PaginationResponse.of(questionReportPage, content)
    }

    @Transactional(readOnly = true)
    fun getQuestionReportDetail(questionReportId: Long?): QuestionReportDetailDto {
        val questionReport = questionReportDomainService.getQuestionReportDetail(questionReportId)
        return QuestionReportDetailDto.from(questionReport)
    }

    fun updateQuestionReportStatus(questionReportId: Long?, reportStatus: ReportStatus?): UpdateQuestionReportResDto {
        if (reportStatus == ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val questionReport = questionReportDomainService.findById(questionReportId)
        
        if (questionReport.reportStatus != ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val reportedUser = questionReport.question.user
        val reporterUser = questionReport.reporter
        
        questionReport.changeQuestionReportStatus(reportStatus)
        
        if (reportStatus == ReportStatus.COMPLETE) {
        questionReport.question.changeQuestionStatus(QuestionStatus.BLOCKED)
        }
        reportProcessingService.processReport(reportedUser, reporterUser, questionReport.content, reportStatus)
        
        return UpdateQuestionReportResDto.from(questionReport.reportStatus)
    }
}
