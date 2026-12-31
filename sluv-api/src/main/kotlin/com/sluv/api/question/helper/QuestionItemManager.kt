package com.sluv.api.question.helper

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.question.dto.request.QuestionItemReqDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.service.QuestionItemDomainService
import org.springframework.stereotype.Component

@Component
class QuestionItemManager(
    private val questionItemDomainService: QuestionItemDomainService,
    private val itemDomainService: ItemDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val itemScrapDomainService: ItemScrapDomainService
) {

    fun saveItems(itemRequests: List<QuestionItemReqDto?>?, question: Question) {
        questionItemDomainService.deleteAllByQuestionId(question.id)
        val requests = itemRequests ?: return
        val questionItems = requests.asSequence().map { request -> createQuestionItem(question, request) }.toUnmodifiableList()

        questionItemDomainService.saveAll(questionItems)
    }

    private fun createQuestionItem(question: Question, requestedItem: QuestionItemReqDto?): QuestionItem {
        val request = requestedItem ?: throw NullPointerException()
        val item = itemDomainService.findById(request.itemId)
        return QuestionItem.toEntity(question, item, request.description, request.representFlag, request.sortOrder)
    }

    fun getQuestionItemResponses(
        questionId: Long?, closets: List<Closet>?,
        voteDataResolver: (Int) -> QuestionVoteDataDto?
    ): List<QuestionItemResDto> {
        return questionItemDomainService.findAllByQuestionId(questionId)
            .asSequence()
            .map { questionItem: QuestionItem ->
                getQuestionItemResponse(
                    questionItem,
                    closets,
                    voteDataResolver
                )
            }
            .toUnmodifiableList()
    }

    private fun getQuestionItemResponse(
        questionItem: QuestionItem, closets: List<Closet>?,
        voteDataResolver: (Int) -> QuestionVoteDataDto?
    ): QuestionItemResDto {
        val item = ItemSimpleDto.of(
            questionItem.item,
            itemImgDomainService.findMainImg(questionItem.item.id),
            itemScrapDomainService.getItemScrapStatus(questionItem.item, closets)
        )

        return QuestionItemResDto.of(questionItem, item, voteDataResolver(questionItem.sortOrder))
    }
}
