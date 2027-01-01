package com.sluv.admin.comment.service

import com.sluv.admin.comment.dto.response.CommentReportDetailResponse
import com.sluv.admin.comment.dto.response.CommentReportInfoDto
import com.sluv.admin.comment.dto.response.UpdateCommentReportResDto
import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.common.service.ReportProcessingService
import com.sluv.domain.comment.enums.CommentStatus
import com.sluv.domain.comment.service.CommentReportDomainService
import com.sluv.domain.common.enums.ReportStatus
import com.sluv.domain.user.exception.InvalidReportStatusException
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service

@Transactional
class CommentReportService(
    private val commentReportDomainService: CommentReportDomainService,
    private val reportProcessingService: ReportProcessingService
) {
    @Transactional(readOnly = true)
    fun getAllCommentReport(pageable: Pageable, reportStatus: ReportStatus?): PaginationResponse<CommentReportInfoDto> {
        val commentReportPage = commentReportDomainService.getAllCommentReport(pageable, reportStatus)
        val content = commentReportPage.content.asSequence()
        .map { commentReport -> CommentReportInfoDto.of(commentReport, commentReport.comment) }
        .toUnmodifiableList()
        return PaginationResponse.of(commentReportPage, content)
    }

    @Transactional(readOnly = true)
    fun getCommentReportDetail(commentReportId: Long?): CommentReportDetailResponse {
        val commentReport = commentReportDomainService.getCommentReportDetail(commentReportId)
        return CommentReportDetailResponse.of(commentReport, commentReport.comment)
    }

    fun updateCommentReportStatus(commentReportId: Long?, reportStatus: ReportStatus?): UpdateCommentReportResDto {
        if (reportStatus == ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val commentReport = commentReportDomainService.findById(commentReportId)
        
        if (commentReport.reportStatus != ReportStatus.WAITING) {
        throw InvalidReportStatusException()
        }
        
        val reportedUser = commentReport.comment.user
        val reporterUser = commentReport.reporter
        
        commentReport.changeCommentReportStatus(reportStatus)
        
        if (reportStatus == ReportStatus.COMPLETE) {
        commentReport.comment.changeStatus(CommentStatus.BLOCKED)
        }
        reportProcessingService.processReport(reportedUser, reporterUser, commentReport.content, reportStatus)
        
        return UpdateCommentReportResDto.from(commentReport.reportStatus)
    }
}
