package com.sluv.api.question.helper

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.question.dto.response.QuestionHomeResDto
import com.sluv.api.question.helper.QuestionImageManager
import com.sluv.domain.comment.repository.CommentRepository
import com.sluv.domain.question.dto.QuestionImgSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.entity.QuestionFind
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionRecommend
import com.sluv.domain.question.entity.QuestionRecommendCategory
import com.sluv.domain.question.exception.QuestionTypeNotFoundException
import com.sluv.domain.question.repository.QuestionLikeRepository
import com.sluv.domain.question.repository.QuestionRecommendCategoryRepository
import com.sluv.domain.user.repository.UserRepository
import org.springframework.stereotype.Component

@Component
class QuestionResponseAssembler(
    private val questionImageManager: QuestionImageManager,
    private val questionLikeRepository: QuestionLikeRepository,
    private val questionRecommendCategoryRepository: QuestionRecommendCategoryRepository,
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository
) {

    fun getQuestionSimpleResponse(question: Question?): QuestionSimpleResDto {
        validateQuestionType(question)
        val targetQuestion = question ?: throw QuestionTypeNotFoundException()
        val images = questionImageManager.getQuestionImages(targetQuestion)
        val itemImages = questionImageManager.getBuyItemMainImages(targetQuestion)

        return assembleSimpleResponse(targetQuestion, images, itemImages)
    }

    fun getQuestionSimpleResponseWithMainImage(question: Question?): QuestionSimpleResDto {
        validateQuestionType(question)
        val targetQuestion = question ?: throw QuestionTypeNotFoundException()
        val images = questionImageManager.getQuestionImagesWithMainImage(targetQuestion)
        val itemImages = questionImageManager.getItemMainImagesForCard(targetQuestion)

        return assembleSimpleResponse(targetQuestion, images, itemImages)
    }

    fun getQuestionHomeResponse(question: Question?): QuestionHomeResDto {
        validateQuestionType(question)
        val question = question ?: throw QuestionTypeNotFoundException()

        val questionImages = questionImageManager.getQuestionImagesForHome(question)
        val writer = userRepository.findById(question.user.id).orElse(null)

        return QuestionHomeResDto.of(question, writer, questionImages)
    }

    fun getQuestionSimpleResponseWithImages(question: Question?): QuestionSimpleResDto {
        validateQuestionType(question)
        val targetQuestion = question ?: throw QuestionTypeNotFoundException()
        val images = questionImageManager.getAllQuestionImages(targetQuestion)
        val itemImages = questionImageManager.getAllItemMainImages(targetQuestion)

        return assembleSimpleResponse(targetQuestion, images, itemImages)
    }

    private fun assembleSimpleResponse(
        question: Question, images: List<QuestionImgSimpleDto>?, itemImages: List<QuestionImgSimpleDto>?
    ): QuestionSimpleResDto {
        val categories = getRecommendCategoryNames(question)
        val likeCount = questionLikeRepository.countByQuestionId(question.id)
        val commentCount = commentRepository.countByQuestionId(question.id)
        val writer = userRepository.findById(question.user.id).orElse(null)

        return QuestionSimpleResDto.of(question, writer, likeCount, commentCount, images, itemImages, categories)
    }

    private fun validateQuestionType(question: Question?) {
        val isBuyOrFind = question is QuestionBuy || question is QuestionFind
        val isHowOrRecommend = question is QuestionHowabout || question is QuestionRecommend
        val isSupported = isBuyOrFind || isHowOrRecommend
        if (isSupported) {
            return
        }

        throw QuestionTypeNotFoundException()
    }

    private fun getRecommendCategoryNames(question: Question): List<String>? {
        if (question !is QuestionRecommend) {
            return null
        }

        return questionRecommendCategoryRepository.findAllByQuestionId(question.id).asSequence()
            .map { obj: QuestionRecommendCategory -> obj.name }
            .toUnmodifiableList()
    }
}
