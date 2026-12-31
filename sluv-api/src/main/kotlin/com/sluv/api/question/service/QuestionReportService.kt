package com.sluv.api.question.service

import com.sluv.api.question.dto.request.QuestionReportReqDto
import com.sluv.api.question.service.QuestionReportService
import com.sluv.domain.question.exception.QuestionReportDuplicateException
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionReportDomainService
import com.sluv.domain.user.service.UserDomainService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionReportService(
    private val userDomainService: UserDomainService,
    private val questionDomainService: QuestionDomainService,
    private val questionReportDomainService: QuestionReportDomainService
) {

    @Transactional
    fun postQuestionReport(userId: Long?, questionId: Long?, dto: QuestionReportReqDto) {
        val user = userDomainService.findById(userId)
        QuestionReportService.log.info(
            "질문 게시글 신고 - 사용자 : {}, 질문 게시글 : {}, 사유 : {}",
            user.id,
            questionId,
            dto.reason
        )

        val reportExists = questionReportDomainService.existsByQuestionIdAndReporterId(questionId, user.id)
        if (reportExists) {
            throw QuestionReportDuplicateException()
        }

        val question = questionDomainService.findById(questionId)
        questionReportDomainService.saveQuestionReport(user, question, dto.reason, dto.content)
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(QuestionReportService::class.java)

    }
}
