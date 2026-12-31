package com.sluv.api.moderation.service

import com.sluv.domain.featureflag.enums.FeatureFlagKey
import com.sluv.domain.featureflag.service.FeatureFlagDomainService
import com.sluv.domain.question.enums.QuestionStatus
import org.springframework.stereotype.Service

@Service
class QuestionModerationStatusService(
    private val featureFlagDomainService: FeatureFlagDomainService
) {

    fun getInitialQuestionStatus(): QuestionStatus {
        if (featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_QUESTION_CREATE_PENDING)) {
            return QuestionStatus.PENDING
        }
        return QuestionStatus.ACTIVE
    }

    fun getUpdateQuestionStatus(): QuestionStatus {
        if (featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_QUESTION_UPDATE_PENDING)) {
            return QuestionStatus.PENDING
        }
        return QuestionStatus.ACTIVE
    }

}
