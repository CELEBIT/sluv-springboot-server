package com.sluv.api.domain.question.helper

import com.sluv.api.question.dto.request.QuestionImgReqDto
import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.api.question.helper.QuestionImageManager
import com.sluv.domain.item.repository.ItemImgRepository
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionImg
import com.sluv.domain.question.repository.QuestionImgRepository
import com.sluv.domain.question.repository.QuestionItemRepository
import com.sluv.domain.question.service.QuestionImgDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class QuestionImageManagerTest {

    @InjectMocks
    private lateinit var questionImageManager: QuestionImageManager

    @Mock
    private lateinit var questionImgDomainService: QuestionImgDomainService

    @Mock
    private lateinit var questionImgRepository: QuestionImgRepository

    @Mock
    private lateinit var questionItemRepository: QuestionItemRepository

    @Mock
    private lateinit var itemImgRepository: ItemImgRepository

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 이미지 목록이 null이면 기존 이미지만 삭제한다.")
    fun saveImagesWithNullRequestTest() {
        // given
        val question = createQuestion(1L)

        // when
        questionImageManager.saveImages(null, question)

        // then
        Mockito.verify(questionImgDomainService).deleteAllByQuestionId(question.getId())
        Mockito.verify(questionImgDomainService, Mockito.never())
            .saveAll(org.mockito.ArgumentMatchers.anyList())
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 이미지 목록을 저장한다.")
    fun saveImagesTest() {
        // given
        val question = createQuestion(1L)
        val requests = java.util.List.of(
            createImageRequest("https://image.test/1.jpg", "대표 이미지", true, 1),
            createImageRequest("https://image.test/2.jpg", "추가 이미지", false, 2)
        )
        // when
        questionImageManager.saveImages(requests, question)
        // then
        Mockito.verify(questionImgDomainService).deleteAllByQuestionId(question.id)
        val captor = org.mockito.kotlin.argumentCaptor<List<QuestionImg>>()
        Mockito.verify(questionImgDomainService).saveAll(captor.capture())
        assertStoredImages(question, captor.lastValue)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 이미지 응답에 투표 데이터를 포함한다.")
    fun getQuestionImageResponsesTest() {
        // given
        val question = createQuestion(1L)
        val image = createDetailImage(question)
        val voteData = QuestionVoteDataDto.of(3L, 75.0)
        Mockito.`when`(questionImgRepository.findAllByQuestionId(1L)).thenReturn(java.util.List.of(image))
        // when
        val responses = questionImageManager.getQuestionImageResponses(1L) { voteData }
        // then
        assertThat(responses).hasSize(1)
        assertDetailResponse(responses[0])
    }

    private fun createQuestion(id: Long): QuestionHowabout {
        return QuestionHowabout.builder()
            .id(id)
            .title("질문 제목")
            .content("질문 내용")
            .build()
    }

    private fun createImageRequest(url: String, description: String, representative: Boolean, sortOrder: Int):
        QuestionImgReqDto {
        return QuestionImgReqDto(url, description, representative, sortOrder)
    }

    private fun createDetailImage(question: QuestionHowabout): QuestionImg {
        return QuestionImg.builder().question(question).imgUrl("https://question-image.test/detail.jpg")
            .description("상세 이미지").sortOrder(2).representFlag(true).build()
    }

    private fun assertStoredImages(question: QuestionHowabout, images: List<QuestionImg>) {
        assertThat(images).hasSize(2)
        assertThat(images[0].question).isEqualTo(question)
        assertThat(images[0].imgUrl).isEqualTo("https://image.test/1.jpg")
        assertThat(images[0].description).isEqualTo("대표 이미지")
        assertThat(images[0].representFlag).isTrue()
        assertThat(images[0].sortOrder).isEqualTo(1)

        assertThat(images[1].question).isEqualTo(question)
        assertThat(images[1].imgUrl).isEqualTo("https://image.test/2.jpg")
        assertThat(images[1].description).isEqualTo("추가 이미지")
        assertThat(images[1].representFlag).isFalse()
        assertThat(images[1].sortOrder).isEqualTo(2)
    }

    private fun assertDetailResponse(response: QuestionImgResDto) {
        assertThat(response.imgUrl).isEqualTo("https://question-image.test/detail.jpg")
        assertThat(response.description).isEqualTo("상세 이미지")
        assertThat(response.representFlag).isTrue()
        assertThat(response.sortOrder).isEqualTo(2)
        assertThat(response.voteNum).isEqualTo(3L)
        assertThat(response.votePercent).isEqualTo(75.0)
    }
}
