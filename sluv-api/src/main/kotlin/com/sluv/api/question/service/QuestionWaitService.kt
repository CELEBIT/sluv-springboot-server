package com.sluv.api.question.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.domain.celeb.entity.Celeb
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionWaitService(
    private val questionDomainService: QuestionDomainService,
    private val userDomainService: UserDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val celebDomainService: CelebDomainService,
    private val questionResponseAssembler: QuestionResponseAssembler
) {

    @Transactional(readOnly = true)
    fun getWaitQuestionBuy(userId: Long?, questionId: Long?): List<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val blockedUserIds = getBlockedUserIds(userId)
        val interestedCelebs = getInterestedCelebs(user)

        return questionDomainService.getWaitQuestionBuy(user, questionId, interestedCelebs, blockedUserIds).asSequence()
            .map { question: QuestionBuy ->
                questionResponseAssembler.getQuestionSimpleResponseWithMainImage(
                    question
                )
            }
            .toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getWaitQuestionFind(userId: Long?, questionId: Long?): List<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val blockedUserIds = getBlockedUserIds(userId)
        val interestedCelebs = getInterestedCelebs(user)

        return questionDomainService.getWaitQuestionFind(user, questionId, interestedCelebs, blockedUserIds).asSequence()
            .map { question: QuestionFind ->
                questionResponseAssembler.getQuestionSimpleResponseWithMainImage(
                    question
                )
            }
            .toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getWaitQuestionHowabout(userId: Long?, questionId: Long?): List<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val blockedUserIds = getBlockedUserIds(userId)

        return questionDomainService.getWaitQuestionHowabout(user, questionId, blockedUserIds).asSequence()
            .map { question: QuestionHowabout ->
                questionResponseAssembler.getQuestionSimpleResponseWithMainImage(
                    question
                )
            }
            .toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getWaitQuestionRecommend(userId: Long?, questionId: Long?): List<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val blockedUserIds = getBlockedUserIds(userId)

        return questionDomainService.getWaitQuestionRecommend(user, questionId, blockedUserIds).asSequence()
            .map { question: QuestionRecommend ->
                questionResponseAssembler.getQuestionSimpleResponseWithMainImage(
                    question
                )
            }
            .toUnmodifiableList()
    }

    private fun getBlockedUserIds(userId: Long?): List<Long> {
        return userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { userBlock: UserBlock -> userBlock.blockedUser.id }
            .toUnmodifiableList()
    }

    private fun getInterestedCelebs(user: User?): List<Celeb>? {
        if (user == null) {
            return mutableListOf()
        }

        return celebDomainService.findInterestedCeleb(user)
    }
}
