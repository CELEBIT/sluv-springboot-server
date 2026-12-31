package com.sluv.api.user.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationCountResponse
import com.sluv.api.user.dto.internal.RecentQuestionMedia
import com.sluv.domain.comment.service.CommentDomainService
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.question.dto.QuestionImgSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.exception.QuestionTypeNotFoundException
import com.sluv.domain.question.service.QuestionImgDomainService
import com.sluv.domain.question.service.QuestionItemDomainService
import com.sluv.domain.question.service.QuestionLikeDomainService
import com.sluv.domain.question.service.QuestionRecommendCategoryDomainService
import com.sluv.domain.question.service.RecentQuestionDomainService
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserRecentService(
    private val itemDomainService: ItemDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val questionImgDomainService: QuestionImgDomainService,
    private val questionItemDomainService: QuestionItemDomainService,
    private val questionLikeDomainService: QuestionLikeDomainService,
    private val recentQuestionDomainService: RecentQuestionDomainService,
    private val questionRecommendCategoryDomainService: QuestionRecommendCategoryDomainService,
    private val commentDomainService: CommentDomainService,
    private val userDomainService: UserDomainService,
    private val userBlockDomainService: UserBlockDomainService
) {

    @Transactional(readOnly = true)
    fun getUserRecentItem(userId: Long?, pageable: Pageable?): PaginationCountResponse<ItemSimpleDto> {
        val user = userDomainService.findById(userId)
        val blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { userBlock: UserBlock -> userBlock.blockedUser.id }
            .toUnmodifiableList()

        val recentItemPage = itemDomainService.getUserAllRecentItem(user, blockUserIds, pageable)

        val content = itemDomainService.getItemSimpleDto(user, recentItemPage.content)

        return PaginationCountResponse<ItemSimpleDto>(
            recentItemPage.hasNext(), recentItemPage.number, content,
            recentItemPage.totalElements
        )
    }

    @Transactional(readOnly = true)
    fun getUserRecentQuestion(userId: Long?, pageable: Pageable?): PaginationCountResponse<QuestionSimpleResDto> {
        val user = userDomainService.findById(userId)
        val blockUserIds = userBlockDomainService.getAllBlockedUser(userId).asSequence()
            .map { userBlock: UserBlock -> userBlock.blockedUser.id }
            .toUnmodifiableList()

        val recentQuestionPage = recentQuestionDomainService.getUserAllRecentQuestion(user, blockUserIds, pageable)

        val content = recentQuestionPage.asSequence().map { question -> assembleRecentQuestion(question) }.toUnmodifiableList()

        return PaginationCountResponse<QuestionSimpleResDto>(
            recentQuestionPage.hasNext(), recentQuestionPage.number, content,
            recentQuestionPage.totalElements
        )
    }

    private fun assembleRecentQuestion(question: Question): QuestionSimpleResDto {
        val media = loadRecentQuestionMedia(question)
        val likeCount = questionLikeDomainService.countByQuestionId(question.id)
        val commentCount = commentDomainService.countByQuestionId(question.id)
        val writer = userDomainService.findByIdOrNull(question.user.id)

        return QuestionSimpleResDto.of(
            question, writer, likeCount, commentCount, media.images, media.itemImages, media.categories
        )
    }

    private fun loadRecentQuestionMedia(question: Question): RecentQuestionMedia {
        return when (question) {
            is QuestionBuy -> loadBuyQuestionMedia(question)
            is QuestionHowabout -> RecentQuestionMedia(null, null, null)
            is QuestionRecommend -> loadRecommendQuestionMedia(question)
            is QuestionFind -> RecentQuestionMedia(null, null, null)
            else -> throw QuestionTypeNotFoundException()
        }
    }

    private fun loadBuyQuestionMedia(question: QuestionBuy): RecentQuestionMedia {
        val images = questionImgDomainService.findAllByQuestionId(question.id).asSequence()
            .map { image -> QuestionImgSimpleDto.of(image) }.toUnmodifiableList()
        val itemImages = questionItemDomainService.findAllByQuestionId(question.id).asSequence()
            .map { item -> loadItemMainImage(item) }.toUnmodifiableList()

        return RecentQuestionMedia(images, itemImages, null)
    }

    private fun loadItemMainImage(item: QuestionItem): QuestionImgSimpleDto {
        val image = itemImgDomainService.findMainImg(item.item.id)
        return QuestionImgSimpleDto.of(image)
    }

    private fun loadRecommendQuestionMedia(question: QuestionRecommend): RecentQuestionMedia {
        val categories = questionRecommendCategoryDomainService.findAllByQuestionId(question.id).asSequence()
            .map { category -> category.name }.toUnmodifiableList()

        return RecentQuestionMedia(null, null, categories)
    }
}
