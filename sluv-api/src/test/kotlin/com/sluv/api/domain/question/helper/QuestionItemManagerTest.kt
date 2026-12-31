package com.sluv.api.domain.question.helper

import com.sluv.api.question.dto.request.QuestionItemReqDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.api.question.helper.QuestionItemManager
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemImg
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.question.entity.QuestionHowabout
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.service.QuestionItemDomainService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class QuestionItemManagerTest {

    @InjectMocks
    private lateinit var questionItemManager: QuestionItemManager

    @Mock
    private lateinit var questionItemDomainService: QuestionItemDomainService

    @Mock
    private lateinit var itemDomainService: ItemDomainService

    @Mock
    private lateinit var itemImgDomainService: ItemImgDomainService

    @Mock
    private lateinit var itemScrapDomainService: ItemScrapDomainService

    private val firstItem = createItem(10L, "첫 번째 아이템")
    private val secondItem = createItem(20L, "두 번째 아이템")

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 아이템 목록이 null이면 기존 아이템만 삭제한다.")
    fun saveItemsWithNullRequestTest() {
        // given
        val question = createQuestion(1L)

        // when
        questionItemManager.saveItems(null, question)

        // then
        Mockito.verify(questionItemDomainService).deleteAllByQuestionId(question.getId())
        Mockito.verify(itemDomainService, Mockito.never())
            .findById(org.mockito.ArgumentMatchers.anyLong())
        Mockito.verify(questionItemDomainService, Mockito.never())
            .saveAll(org.mockito.ArgumentMatchers.anyList())
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 아이템 목록을 저장한다.")
    fun saveItemsTest() {
        // given
        val question = createQuestion(1L)
        val requests = prepareItemRequests()
        // when
        questionItemManager.saveItems(requests, question)
        // then
        Mockito.verify(questionItemDomainService).deleteAllByQuestionId(question.id)
        Mockito.verify(itemDomainService).findById(firstItem.id)
        Mockito.verify(itemDomainService).findById(secondItem.id)
        val captor = org.mockito.kotlin.argumentCaptor<List<QuestionItem>>()
        Mockito.verify(questionItemDomainService).saveAll(captor.capture())
        assertStoredItems(question, captor.lastValue)
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("질문 아이템 응답에 아이템 정보와 투표 데이터를 포함한다.")
    fun getQuestionItemResponsesTest() {
        // given
        val question = createQuestion(1L)
        val item = createItem(10L, "아이템")
        prepareItemResponse(question, item)
        val voteData = QuestionVoteDataDto.of(5L, 50.0)
        // when
        val responses = questionItemManager.getQuestionItemResponses(1L, java.util.List.of()) { voteData }
        // then
        assertThat(responses).hasSize(1)
        assertItemResponse(responses[0], item)
    }

    private fun createQuestion(id: Long): QuestionHowabout {
        return QuestionHowabout.builder()
            .id(id)
            .title("질문 제목")
            .content("질문 내용")
            .build()
    }

    private fun createItem(id: Long, name: String): Item {
        val brand = NewBrand.builder().id(30L).brandName("브랜드").build()
        val celeb = NewCeleb.builder().id(40L).celebName("셀럽").build()
        return Item.builder().id(id).newBrand(brand).newCeleb(celeb)
            .name(name).price(0).build()
    }

    private fun prepareItemRequests(): MutableList<QuestionItemReqDto> {
        val first = QuestionItemReqDto(firstItem.id, "대표 아이템", true, 1)
        val second = QuestionItemReqDto(secondItem.id, "추가 아이템", false, 2)
        Mockito.`when`(itemDomainService.findById(firstItem.id)).thenReturn(firstItem)
        Mockito.`when`(itemDomainService.findById(secondItem.id)).thenReturn(secondItem)
        return java.util.List.of(first, second)
    }

    private fun assertStoredItems(question: QuestionHowabout, items: List<QuestionItem>) {
        assertThat(items).hasSize(2)
        assertThat(items[0].question).isEqualTo(question)
        assertThat(items[0].item).isEqualTo(firstItem)
        assertThat(items[0].description).isEqualTo("대표 아이템")
        assertThat(items[0].representFlag).isTrue()
        assertThat(items[0].sortOrder).isEqualTo(1)

        assertThat(items[1].question).isEqualTo(question)
        assertThat(items[1].item).isEqualTo(secondItem)
        assertThat(items[1].description).isEqualTo("추가 아이템")
        assertThat(items[1].representFlag).isFalse()
        assertThat(items[1].sortOrder).isEqualTo(2)
    }

    private fun prepareItemResponse(question: QuestionHowabout, item: Item) {
        val questionItem = QuestionItem.builder().question(question).item(item).description("질문 아이템")
            .representFlag(true).sortOrder(2).build()
        val mainImage = ItemImg.builder().item(item).itemImgUrl("https://item-image.test/main.jpg")
            .representFlag(true).sortOrder(1).build()

        Mockito.`when`(questionItemDomainService.findAllByQuestionId(1L)).thenReturn(java.util.List.of(questionItem))
        Mockito.`when`(itemImgDomainService.findMainImg(item.id)).thenReturn(mainImage)
        Mockito.`when`(itemScrapDomainService.getItemScrapStatus(item, java.util.List.of())).thenReturn(false)
    }

    private fun assertItemResponse(response: QuestionItemResDto, item: Item) {
        val responseItem = requireNotNull(response.item)
        assertThat(responseItem.itemId).isEqualTo(item.id)
        assertThat(responseItem.imgUrl).isEqualTo("https://item-image.test/main.jpg")
        assertThat(response.description).isEqualTo("질문 아이템")
        assertThat(response.representFlag).isTrue()
        assertThat(response.sortOrder).isEqualTo(2)
        assertThat(response.voteNum).isEqualTo(5L)
        assertThat(response.votePercent).isEqualTo(50.0)
    }
}
