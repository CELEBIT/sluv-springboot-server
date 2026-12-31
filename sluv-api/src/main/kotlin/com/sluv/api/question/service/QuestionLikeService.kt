package com.sluv.api.question.service

import com.sluv.api.question.service.QuestionLikeService
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionLikeDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.alarm.service.QuestionAlarmService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionLikeService(
    private val userDomainService: UserDomainService,
    private val questionDomainService: QuestionDomainService,
    private val questionLikeDomainService: QuestionLikeDomainService,
    private val questionAlarmService: QuestionAlarmService
) {

    @Transactional
    fun postQuestionLike(userId: Long?, questionId: Long?) {
        val user = userDomainService.findById(userId)
        log.info("질문 게시글 좋아요 - 사용자 : {}, 질문 게시글 : {}", user.id, questionId)

        val likeStatus = questionLikeDomainService.existsByQuestionIdAndUserId(questionId, user.id)
        val question = questionDomainService.findById(questionId)
        val hasLike = likeStatus ?: throw NullPointerException()
        if (hasLike) {
            questionLikeDomainService.deleteByQuestionIdAndUserId(questionId, user.id)
            return
        }

        questionLikeDomainService.saveQuestionLike(user, question)
        questionAlarmService.sendAlarmAboutQuestionLike(user.id, question.id)
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(QuestionLikeService::class.java)

    }
}
