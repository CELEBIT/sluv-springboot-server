package com.sluv.api.question.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.question.dto.response.QuestionHomeResDto
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionRankService(
    private val questionDomainService: QuestionDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val questionResponseAssembler: QuestionResponseAssembler
) {

    @Transactional(readOnly = true)
    fun getDailyHotQuestions(userId: Long?): List<QuestionHomeResDto> {
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getDailyHotQuestion(blockedUserIds)

        return questions.asSequence()
            .map { question: Question ->
                questionResponseAssembler.getQuestionHomeResponse(
                    question
                )
            }
            .toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getWeeklyHotQuestions(userId: Long?, pageable: Pageable?): PaginationResponse<QuestionSimpleResDto>? {
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getWeeklyHotQuestion(blockedUserIds, pageable)

        val questionResponses = questions.asSequence()
            .map { question: Question ->
                questionResponseAssembler.getQuestionSimpleResponseWithImages(
                    question
                )
            }
            .toUnmodifiableList()

        return PaginationResponse.of(questions, questionResponses)
    }

    private fun getBlockedUserIds(userId: Long?): List<Long> {
        if (userId == null) {
            return mutableListOf()
        }

        return userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { userBlock: UserBlock -> userBlock.blockedUser.id }
            .toUnmodifiableList()
    }

}
