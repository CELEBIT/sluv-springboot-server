package com.sluv.api.question.service

import com.sluv.domain.question.service.RecentQuestionDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionWithdrawService(
    private val recentQuestionDomainService: RecentQuestionDomainService
) {

    @Transactional
    fun withdrawQuestionByUserId(userId: Long?) {
        recentQuestionDomainService.deleteAllByUserId(userId)
    }

}
