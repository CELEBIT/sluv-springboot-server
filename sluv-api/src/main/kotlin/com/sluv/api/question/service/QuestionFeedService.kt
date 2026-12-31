package com.sluv.api.question.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.question.dto.response.QuestionBuySimpleResDto
import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionImg
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.entity.QuestionVote
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionImgDomainService
import com.sluv.domain.question.service.QuestionItemDomainService
import com.sluv.domain.question.service.QuestionVoteDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionFeedService(
    private val questionDomainService: QuestionDomainService,
    private val userBlockDomainService: UserBlockDomainService,
    private val questionResponseAssembler: QuestionResponseAssembler,
    private val questionImgDomainService: QuestionImgDomainService,
    private val questionItemDomainService: QuestionItemDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val questionVoteDomainService: QuestionVoteDomainService,
    private val userDomainService: UserDomainService,
    private val questionVoteService: QuestionVoteService
) {

    @Transactional(readOnly = true)
    fun getTotalQuestions(userId: Long?, pageable: Pageable?): PaginationResponse<QuestionSimpleResDto>? {
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getTotalQuestionList(blockedUserIds, pageable)

        return toQuestionSimpleResponse(questions)
    }

    @Transactional(readOnly = true)
    fun getFindQuestions(userId: Long?, celebId: Long?, isNewCeleb: Boolean?, pageable: Pageable?):
        PaginationResponse<QuestionSimpleResDto>? {
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getQuestionFindList(
            celebId,
            isNewCeleb,
            blockedUserIds,
            pageable
        )

        return toQuestionSimpleResponse(questions)
    }

    @Transactional(readOnly = true)
    fun getHowaboutQuestions(userId: Long?, pageable: Pageable?): PaginationResponse<QuestionSimpleResDto>? {
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getQuestionHowaboutList(blockedUserIds, pageable)

        return toQuestionSimpleResponse(questions)
    }

    @Transactional(readOnly = true)
    fun getRecommendQuestions(userId: Long?, hashtag: String?, pageable: Pageable?):
        PaginationResponse<QuestionSimpleResDto>? {
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getQuestionRecommendList(
            hashtag,
            blockedUserIds,
            pageable
        )

        return toQuestionSimpleResponse(questions)
    }

    @Transactional(readOnly = true)
    fun getBuyQuestions(userId: Long?, voteStatus: String?, pageable: Pageable?):
        PaginationResponse<QuestionBuySimpleResDto>? {
        val user = userDomainService.findById(userId)
        val blockedUserIds = getBlockedUserIds(userId)
        val questions = questionDomainService.getQuestionBuyList(voteStatus, blockedUserIds, pageable)
        val questionResponses = questions.asSequence()
            .map { question: QuestionBuy -> getBuyQuestionResponse(user, question) }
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

    private fun toQuestionSimpleResponse(questions: Page<out Question>): PaginationResponse<QuestionSimpleResDto>? {
        val questionResponses = questions.asSequence()
            .map { question: Question ->
                questionResponseAssembler.getQuestionSimpleResponseWithMainImage(
                    question
                )
            }
            .toUnmodifiableList()

        return PaginationResponse.of(questions, questionResponses)
    }

    private fun getBuyQuestionResponse(user: User?, question: QuestionBuy): QuestionBuySimpleResDto {
        val questionImages = getBuyQuestionImages(question)
        val questionItems = getBuyQuestionItems(question)
        val voteCount = questionVoteService.getTotalVoteCount(questionImages, questionItems)
        val questionVote = getQuestionVote(user, question)
        val writer = userDomainService.findByIdOrNull(question.user.id)

        return QuestionBuySimpleResDto.of(
            user,
            question,
            writer,
            voteCount,
            questionImages,
            questionItems,
            question.voteEndTime,
            questionVote
        )
    }

    private fun getBuyQuestionImages(question: QuestionBuy): List<QuestionImgResDto> {
        return questionImgDomainService.findAllByQuestionId(question.id).asSequence()
            .map { questionImg: QuestionImg -> this.getBuyQuestionImage(questionImg) }
            .toUnmodifiableList()
    }

    private fun getBuyQuestionImage(questionImg: QuestionImg): QuestionImgResDto {
        val voteData = questionVoteService.getVoteData(
            questionImg.question.id,
            questionImg.sortOrder.toLong()
        )

        return QuestionImgResDto.of(questionImg, voteData)
    }

    private fun getBuyQuestionItems(question: QuestionBuy): List<QuestionItemResDto> {
        return questionItemDomainService.findAllByQuestionId(question.id).asSequence()
            .map { questionItem: QuestionItem -> this.getBuyQuestionItem(questionItem) }
            .toUnmodifiableList()
    }

    private fun getBuyQuestionItem(questionItem: QuestionItem): QuestionItemResDto {
        val item = ItemSimpleDto.of(
            questionItem.item,
            itemImgDomainService.findMainImg(questionItem.item.id),
            null
        )
        val voteData = questionVoteService.getVoteData(
            questionItem.question.id,
            questionItem.sortOrder.toLong()
        )

        return QuestionItemResDto.of(questionItem, item, voteData)
    }

    private fun getQuestionVote(user: User?, question: QuestionBuy): QuestionVote? {
        if (user == null) {
            return null
        }

        return questionVoteDomainService.findByQuestionIdAndUserIdOrNull(question.id, user.id)
    }

}
