package com.sluv.api.moderation.service

import com.sluv.domain.featureflag.enums.FeatureFlagKey
import com.sluv.domain.featureflag.service.FeatureFlagDomainService
import com.sluv.domain.moderation.service.ModerationJobDomainService
import com.sluv.domain.question.entity.Question
import org.springframework.stereotype.Service

@Service
class QuestionModerationService(
    private val featureFlagDomainService: FeatureFlagDomainService,
    private val moderationJobDomainService: ModerationJobDomainService
) {

    fun createQuestionJobIfEnabled(question: Question) {
        if (!featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_JOB_CREATION)) {
            return
        }
        moderationJobDomainService.createQuestionJobIfAbsent(question.id, question.user.id)
    }

}
