package com.sluv.api.domain.moderation.service

import org.mockito.Mockito.`when`

import com.sluv.api.moderation.service.QuestionModerationStatusService
import com.sluv.domain.featureflag.enums.FeatureFlagKey
import com.sluv.domain.featureflag.service.FeatureFlagDomainService
import com.sluv.domain.question.enums.QuestionStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
@ExtendWith(MockitoExtension::class)
class QuestionModerationStatusServiceTest {
 @InjectMocks private lateinit var questionModerationStatusService: QuestionModerationStatusService
 @Mock private lateinit var featureFlagDomainService: FeatureFlagDomainService

 @Test
 @DisplayName("질문 생성 PENDING 플래그가 true면 생성 상태는 PENDING이다.")
    fun getInitialQuestionStatusWithPendingFlagEnabledTest() {
           // given
           `when`(featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_QUESTION_CREATE_PENDING))
                   .thenReturn(true)

           // when
           val status = questionModerationStatusService.getInitialQuestionStatus()

           // then
           assertThat(status).isEqualTo(QuestionStatus.PENDING)
    }

 @Test
 @DisplayName("질문 생성 PENDING 플래그가 false면 생성 상태는 ACTIVE다.")
    fun getInitialQuestionStatusWithPendingFlagDisabledTest() {
           // given
           `when`(featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_QUESTION_CREATE_PENDING))
                   .thenReturn(false)

           // when
           val status = questionModerationStatusService.getInitialQuestionStatus()

           // then
           assertThat(status).isEqualTo(QuestionStatus.ACTIVE)
    }

 @Test
 @DisplayName("질문 수정 PENDING 플래그가 true면 수정 상태는 PENDING이다.")
    fun getUpdateQuestionStatusWithPendingFlagEnabledTest() {
           // given
           `when`(featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_QUESTION_UPDATE_PENDING))
                   .thenReturn(true)

           // when
           val status = questionModerationStatusService.getUpdateQuestionStatus()

           // then
           assertThat(status).isEqualTo(QuestionStatus.PENDING)
    }

 @Test
 @DisplayName("질문 수정 PENDING 플래그가 false면 수정 상태는 ACTIVE다.")
    fun getUpdateQuestionStatusWithPendingFlagDisabledTest() {
           // given
           `when`(featureFlagDomainService.isEnabled(FeatureFlagKey.MODERATION_QUESTION_UPDATE_PENDING))
                   .thenReturn(false)

           // when
           val status = questionModerationStatusService.getUpdateQuestionStatus()

           // then
           assertThat(status).isEqualTo(QuestionStatus.ACTIVE)
    }
}
