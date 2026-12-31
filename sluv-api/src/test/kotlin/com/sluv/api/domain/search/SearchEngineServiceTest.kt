package com.sluv.api.domain.search

import com.sluv.api.question.helper.QuestionResponseAssembler
import com.sluv.api.search.engine.SearchEngine
import com.sluv.api.search.service.SearchEngineService
import com.sluv.api.search.service.SearchService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.exception.QuestionTypeNotFoundException
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.search.dto.SearchFilterReqDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserDomainService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest

class SearchEngineServiceTest {
    private val engine = mock(SearchEngine::class.java)
    private val records = mock(SearchService::class.java)
    private val items = mock(ItemDomainService::class.java)
    private val users = mock(UserDomainService::class.java)
    private val questions = mock(QuestionDomainService::class.java)
    private val service = SearchEngineService(engine, records, mock(QuestionResponseAssembler::class.java),
        items, users, mock(FollowDomainService::class.java), questions)
    private val pageable = PageRequest.of(0, 4)

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = ["Buy", "Find", "How", "Recommend"])
    fun dispatchesQuestionType(type: String?) {
        // given
        stubQuestionPages()
        // when
        val result = service.getSearchQuestion(1L, "coat", type, pageable).get()
        // then
        assertTrue(requireNotNull(result.content).isEmpty())
        verifyQuestionQuery(type)
        verify(records).postRecentSearch(1L, "coat")
        verify(records).postSearchData("coat")
    }

    @Test
    fun rejectsUnsupportedTypeBeforeRecordingSearch() {
        // given
        `when`(users.findById(1L)).thenReturn(User.builder().id(1L).build())
        `when`(engine.getSearchQuestionIds("coat")).thenReturn(listOf(2L))
        // when
        val error = assertThrows(QuestionTypeNotFoundException::class.java) {
            service.getSearchQuestion(1L, "coat", "unknown", pageable)
        }
        // then
        assertNotNull(error)
        verifyNoInteractions(records)
    }

    @Test
    fun itemCountUsesEngineIdsAndFilter() {
        // given
        val filter = SearchFilterReqDto()
        `when`(engine.getSearchItemIds("coat")).thenReturn(listOf(2L))
        `when`(items.getSearchItemCount(listOf(2L), filter)).thenReturn(3L)
        // when
        val response = service.getSearchItemCount("coat", filter)
        // then
        assertEquals(3L, response.itemCount)
    }

    private fun stubQuestionPages() {
        `when`(users.findById(1L)).thenReturn(User.builder().id(1L).build())
        `when`(engine.getSearchQuestionIds("coat")).thenReturn(listOf(2L))
        `when`(questions.getSearchQuestion(listOf(2L), pageable)).thenReturn(Page.empty<Question>(pageable))
        `when`(questions.getSearchQuestionBuy(listOf(2L), pageable)).thenReturn(Page.empty<Question>(pageable))
        `when`(questions.getSearchQuestionFind(listOf(2L), pageable)).thenReturn(Page.empty<Question>(pageable))
        `when`(questions.getSearchQuestionHowabout(listOf(2L), pageable)).thenReturn(Page.empty<Question>(pageable))
        `when`(questions.getSearchQuestionRecommend(listOf(2L), pageable)).thenReturn(Page.empty<Question>(pageable))
    }

    private fun verifyQuestionQuery(type: String?) {
        when (type) {
            null -> verify(questions).getSearchQuestion(listOf(2L), pageable)
            "Buy" -> verify(questions).getSearchQuestionBuy(listOf(2L), pageable)
            "Find" -> verify(questions).getSearchQuestionFind(listOf(2L), pageable)
            "How" -> verify(questions).getSearchQuestionHowabout(listOf(2L), pageable)
            "Recommend" -> verify(questions).getSearchQuestionRecommend(listOf(2L), pageable)
            else -> fail("unsupported type in test")
        }
    }
}
