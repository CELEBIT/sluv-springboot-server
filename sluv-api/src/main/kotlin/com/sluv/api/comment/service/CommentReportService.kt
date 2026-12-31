package com.sluv.api.comment.service

import com.sluv.api.comment.dto.request.CommentReportPostRequest
import com.sluv.domain.comment.exception.CommentReportDuplicateException
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.comment.service.CommentReportDomainService
import com.sluv.domain.user.service.UserDomainService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CommentReportService(
    private val commentDomainService: CommentDomainService,
    private val commentReportDomainService: CommentReportDomainService,
    private val userDomainService: UserDomainService
) {

    /**
     * 댓글 신고
     */
    @Transactional
    fun postCommentReport(userId: Long?, commentId: Long?, request: CommentReportPostRequest) {
        val user = userDomainService.findById(userId)

        CommentReportService.log.info(
            "댓글 신고 - 사용자 : {}, 신고 댓글 : {}",
            user.id,
            commentId
        )
        val reportStatus = commentReportDomainService.existsByReporterIdAndCommentId(user.id, commentId)

        if (reportStatus) {
            throw CommentReportDuplicateException()
        }

        val comment = commentDomainService.findById(commentId)
        commentReportDomainService.saveCommentReport(comment, user, request.reason, request.content)
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(CommentReportService::class.java)

    }
}
