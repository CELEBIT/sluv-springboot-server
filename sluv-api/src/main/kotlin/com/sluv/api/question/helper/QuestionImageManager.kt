package com.sluv.api.question.helper

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.question.dto.request.QuestionImgReqDto
import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.domain.item.repository.ItemImgRepository
import com.sluv.domain.question.dto.QuestionImgSimpleDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionImg
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.repository.QuestionImgRepository
import com.sluv.domain.question.repository.QuestionItemRepository
import com.sluv.domain.question.service.QuestionImgDomainService
import java.util.Arrays
import java.util.Comparator
import org.springframework.stereotype.Component

@Component
class QuestionImageManager(
    private val questionImgDomainService: QuestionImgDomainService,
    private val questionImgRepository: QuestionImgRepository,
    private val questionItemRepository: QuestionItemRepository,
    private val itemImgRepository: ItemImgRepository
) {

    fun saveImages(imageRequests: List<QuestionImgReqDto?>?, question: Question) {
        questionImgDomainService.deleteAllByQuestionId(question.id)
        val requests = imageRequests ?: return
        val images = requests.asSequence().map { request -> createQuestionImage(question, request) }.toUnmodifiableList()

        questionImgDomainService.saveAll(images)
    }

    private fun createQuestionImage(question: Question, requestedImage: QuestionImgReqDto?): QuestionImg {
        val request = requestedImage ?: throw NullPointerException()
        return QuestionImg.toEntity(question, request.imgUrl, request.description, request.representFlag, request.sortOrder)
    }

    fun getQuestionImageResponses(questionId: Long?, voteDataResolver: (Int) -> QuestionVoteDataDto?):
        List<QuestionImgResDto> {
        return questionImgRepository.findAllByQuestionId(questionId)
            .asSequence()
            .map { questionImg: QuestionImg ->
                QuestionImgResDto.of(
                    questionImg,
                    voteDataResolver(questionImg.sortOrder)
                )
            }
            .toUnmodifiableList()
    }

    fun getQuestionImages(question: Question?): List<QuestionImgSimpleDto>? {
        if (question !is QuestionBuy) {
            return null
        }

        return getAllQuestionImages(question)
    }

    fun getAllQuestionImages(question: Question): List<QuestionImgSimpleDto> {
        return questionImgRepository.findAllByQuestionId(question.id).asSequence()
            .map { questionImg: QuestionImg -> QuestionImgSimpleDto.of(questionImg) }
            .toUnmodifiableList()
    }

    fun getQuestionImagesWithMainImage(question: Question): List<QuestionImgSimpleDto>? {
        if (question is QuestionBuy) {
            return getQuestionImages(question)
        }

        val questionImages = mutableListOf<QuestionImgSimpleDto>()
        val mainQuestionImage = questionImgRepository.findByQuestionIdAndRepresentFlag(question.id, true)
        if (mainQuestionImage != null) {
            questionImages.add(QuestionImgSimpleDto.of(mainQuestionImage))
        }

        val itemMainImage = getItemMainImage(question)
        if (itemMainImage != null) {
            questionImages.add(itemMainImage)
        }

        return questionImages
    }

    fun getBuyItemMainImages(question: Question?): List<QuestionImgSimpleDto>? {
        if (question !is QuestionBuy) {
            return null
        }

        return getAllItemMainImages(question)
    }

    fun getAllItemMainImages(question: Question): List<QuestionImgSimpleDto> {
        return questionItemRepository.findAllByQuestionId(question.id).asSequence()
            .map { questionItem: QuestionItem ->
                val mainImg = itemImgRepository.findMainImg(questionItem.item.id)
                QuestionImgSimpleDto.of(mainImg)
            }
            .toUnmodifiableList()
    }

    fun getItemMainImagesForCard(question: Question?): List<QuestionImgSimpleDto>? {
        if (question !is QuestionBuy) {
            return mutableListOf()
        }

        return getBuyItemMainImages(question)
    }

    fun getItemMainImage(question: Question): QuestionImgSimpleDto? {
        val mainQuestionItem = questionItemRepository.findByQuestionIdAndRepresentFlag(question.id, true)
        if (mainQuestionItem == null) {
            return null
        }

        val mainItemImage = itemImgRepository.findMainImg(mainQuestionItem.item.id)
        return QuestionImgSimpleDto.of(mainItemImage)
    }

    fun getQuestionImagesForHome(question: Question): List<QuestionImgSimpleDto>? {
        if (question is QuestionBuy) return getBuyImagesForHome(question)

        val imageUrl = getHomeImageUrl(question) ?: return null
        return Arrays.asList(QuestionImgSimpleDto(imageUrl, 0L))
    }

    private fun getBuyImagesForHome(question: QuestionBuy): List<QuestionImgSimpleDto> {
        val images = mutableListOf<QuestionImgSimpleDto>()
        images.addAll(getQuestionImages(question) ?: throw NullPointerException())
        images.addAll(getBuyItemMainImages(question) ?: throw NullPointerException())
        images.sortWith(Comparator.comparing { image -> image.sortOrder })

        return images
    }

    private fun getHomeImageUrl(question: Question): String? {
        val mainImage = questionImgRepository.findByQuestionIdAndRepresentFlag(question.id, true)
        val mainItem = questionItemRepository.findByQuestionIdAndRepresentFlag(question.id, true)

        return when {
            mainImage != null -> mainImage.imgUrl
            mainItem != null -> itemImgRepository.findMainImg(mainItem.item.id).itemImgUrl
            else -> null
        }
    }
}
