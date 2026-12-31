package com.sluv.api.domain.question.service

import com.sluv.api.question.dto.response.QuestionBuySimpleResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.question.service.*
import com.sluv.domain.auth.enums.SnsType
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemImg
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.question.entity.*
import com.sluv.domain.question.service.*
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.*
import java.time.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

@ExtendWith(MockitoExtension::class)
class QuestionFeedServiceTest {
    @InjectMocks lateinit var questionFeedService: QuestionFeedService
    @Mock lateinit var questionDomainService: QuestionDomainService
    @Mock lateinit var userBlockDomainService: UserBlockDomainService
    @Mock lateinit var questionResponseAssembler: QuestionResponseAssembler
    @Mock lateinit var questionImgDomainService: QuestionImgDomainService
    @Mock lateinit var questionItemDomainService: QuestionItemDomainService
    @Mock lateinit var itemImgDomainService: ItemImgDomainService
    @Mock lateinit var questionVoteDomainService: QuestionVoteDomainService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var questionVoteService: QuestionVoteService

    private val pageable = PageRequest.of(0, 10)
    private val user = createUser(1L)
    private val writer = createUser(2L)
    private val buyQuestion = QuestionBuy.builder().id(15L).user(writer).title("Buy 질문")
        .content("질문 내용").voteEndTime(LocalDateTime.of(2026, 4, 20, 12, 0)).build()
    private val buyItem = createItem(20L)

    @Test fun getTotalQuestionsTest() {
        // given
        val blockedUser = createUser(2L)
        val question = QuestionHowabout.builder().id(10L).user(user).title("전체 질문").build()
        val response = prepareSimpleResponse(question)
        val block = UserBlock.builder().user(user).blockedUser(blockedUser).build()
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(block))
        whenever(questionDomainService.getTotalQuestionList(listOf(2L), pageable))
            .thenReturn(PageImpl(listOf(question), pageable, 1))
        // when
        val result = requireNotNull(questionFeedService.getTotalQuestions(1L, pageable))
        // then
        assertThat(result.content).containsExactly(response)
        verify(questionDomainService).getTotalQuestionList(listOf(2L), pageable)
    }

    @Test fun getTotalQuestionsWithoutUserTest() {
        // given
        val question = QuestionHowabout.builder().id(11L).user(user).title("전체 질문").build()
        val response = prepareSimpleResponse(question)
        whenever(questionDomainService.getTotalQuestionList(emptyList(), pageable))
            .thenReturn(PageImpl(listOf(question), pageable, 1))
        // when
        val result = requireNotNull(questionFeedService.getTotalQuestions(null, pageable))
        // then
        assertThat(result.content).containsExactly(response)
        verify(userBlockDomainService, never()).getAllBlockedUser(anyOrNull())
    }

    @Test fun getFindQuestionsTest() {
        // given
        val question = QuestionFind.builder().id(12L).user(user).title("Find 질문").build()
        val response = prepareSimpleResponse(question)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(emptyList())
        whenever(questionDomainService.getQuestionFindList(20L, false, emptyList(), pageable))
            .thenReturn(PageImpl(listOf(question), pageable, 1))
        // when
        val result = requireNotNull(questionFeedService.getFindQuestions(1L, 20L, false, pageable))
        // then
        assertThat(result.content).containsExactly(response)
        verify(questionDomainService).getQuestionFindList(20L, false, emptyList(), pageable)
    }

    @Test fun getHowaboutQuestionsTest() {
        // given
        val question = QuestionHowabout.builder().id(13L).user(user).title("How 질문").build()
        val response = prepareSimpleResponse(question)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(emptyList())
        whenever(questionDomainService.getQuestionHowaboutList(emptyList(), pageable))
            .thenReturn(PageImpl(listOf(question), pageable, 1))
        // when
        val result = requireNotNull(questionFeedService.getHowaboutQuestions(1L, pageable))
        // then
        assertThat(result.content).containsExactly(response)
        verify(questionDomainService).getQuestionHowaboutList(emptyList(), pageable)
    }

    @Test fun getRecommendQuestionsTest() {
        // given
        val question = QuestionRecommend.builder().id(14L).user(user).title("Recommend 질문").build()
        val response = prepareSimpleResponse(question)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(emptyList())
        whenever(questionDomainService.getQuestionRecommendList("상의", emptyList(), pageable))
            .thenReturn(PageImpl(listOf(question), pageable, 1))
        // when
        val result = requireNotNull(questionFeedService.getRecommendQuestions(1L, "상의", pageable))
        // then
        assertThat(result.content).containsExactly(response)
        verify(questionDomainService).getQuestionRecommendList("상의", emptyList(), pageable)
    }

    @Test fun getBuyQuestionsTest() {
        // given
        prepareBuyPage()
        prepareBuyMedia()
        prepareBuyVotes()
        // when
        val result = requireNotNull(questionFeedService.getBuyQuestions(1L, "all", pageable))
        // then
        assertThat(result.content).hasSize(1)
        assertBuyResponse(requireNotNull(result.content)[0])
        verify(questionDomainService).getQuestionBuyList("all", listOf(3L), pageable)
    }

    private fun prepareSimpleResponse(question: Question): QuestionSimpleResDto {
        val response = QuestionSimpleResDto.builder().id(question.id).title("질문 피드").build()
        whenever(questionResponseAssembler.getQuestionSimpleResponseWithMainImage(question)).thenReturn(response)
        return response
    }

    private fun prepareBuyPage() {
        val blockedUser = createUser(3L)
        val block = UserBlock.builder().user(user).blockedUser(blockedUser).build()
        whenever(userDomainService.findById(1L)).thenReturn(user)
        whenever(userBlockDomainService.getAllBlockedUser(1L)).thenReturn(listOf(block))
        whenever(questionDomainService.getQuestionBuyList("all", listOf(3L), pageable))
            .thenReturn(PageImpl(listOf(buyQuestion), pageable, 1))
        whenever(userDomainService.findByIdOrNull(2L)).thenReturn(writer)
    }

    private fun prepareBuyMedia() {
        val image = QuestionImg.builder().question(buyQuestion).imgUrl("https://question-image.test/buy.jpg")
            .sortOrder(1).representFlag(true).build()
        val item = QuestionItem.builder().question(buyQuestion).item(buyItem)
            .sortOrder(2).representFlag(true).build()
        val mainImage = ItemImg.builder().item(buyItem).itemImgUrl("https://item-image.test/buy.jpg")
            .sortOrder(1).representFlag(true).build()

        whenever(questionImgDomainService.findAllByQuestionId(15L)).thenReturn(listOf(image))
        whenever(questionItemDomainService.findAllByQuestionId(15L)).thenReturn(listOf(item))
        whenever(itemImgDomainService.findMainImg(20L)).thenReturn(mainImage)
    }

    private fun prepareBuyVotes() {
        val vote = QuestionVote.builder().question(buyQuestion).user(user).voteSortOrder(2L).build()
        whenever(questionVoteService.getVoteData(15L, 1L)).thenReturn(QuestionVoteDataDto.of(4L, 40.0))
        whenever(questionVoteService.getVoteData(15L, 2L)).thenReturn(QuestionVoteDataDto.of(6L, 60.0))
        whenever(questionVoteService.getTotalVoteCount(any(), any())).thenReturn(10L)
        whenever(questionVoteDomainService.findByQuestionIdAndUserIdOrNull(15L, 1L)).thenReturn(vote)
    }

    private fun assertBuyResponse(response: QuestionBuySimpleResDto) {
        assertThat(response.qType).isEqualTo("Buy")
        assertThat(response.voteNum).isEqualTo(10L)
        assertThat(response.voteStatus).isTrue()
        assertThat(response.selectedVoteNum).isEqualTo(2L)
        assertThat(response.imgList).hasSize(1)
        assertThat(response.itemImgList).hasSize(1)
    }

    private fun createUser(id: Long): User {
        return User.builder().id(id).email("user@test.com").snsType(SnsType.ETC).build()
    }

    private fun createItem(id: Long): Item {
        val brand = NewBrand.builder().id(30L).brandName("브랜드").build()
        val celeb = NewCeleb.builder().id(40L).celebName("셀럽").build()
        return Item.builder().id(id).newBrand(brand).newCeleb(celeb).name("아이템").price(10000).build()
    }
}
