package com.sluv.api.domain.search

import org.mockito.Mockito.`when`

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.search.service.SearchEngineService
import com.sluv.api.search.service.SearchEngineTotalService
import com.sluv.api.search.service.SearchService
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.search.dto.SearchFilterReqDto
import com.sluv.domain.user.dto.UserSearchInfoDto
import java.util.concurrent.CompletableFuture
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.springframework.data.domain.Pageable

class SearchAggregateTest {
    private val engine = mock(SearchEngineService::class.java)
    private val records = mock(SearchService::class.java)
    private val service = SearchEngineTotalService(engine, records)

    @Test
    fun fillsQuestionGroupsWithoutTruncatingLegacyResult() {
        // given
        stubPages(2, 3)
        // when
        val result = service.getSearchTotal(1L, "청바지")
        // then
        assertEquals(5, result.questionList?.size)
        verify(records).postRecentSearch(1L, "청바지")
        verify(records).postSearchData("청바지")
    }

    @Test
    fun keepsFindResultsWhenAlreadyFull() {
        // given
        stubPages(4, 3)
        // when
        val result = service.getSearchTotal(1L, "청바지")
        // then
        assertEquals(4, result.questionList?.size)
        assertEquals(true, result.itemList?.isEmpty())
        assertEquals(true, result.userList?.isEmpty())
    }

    private fun stubPages(findCount: Int, howCount: Int) {
        val items = PaginationResponse<ItemSimpleDto>(false, 0, emptyList())
        `when`(engine.getSearchItem(eq(1L), eq("청바지"), any<SearchFilterReqDto>(), any<Pageable>()))
            .thenReturn(CompletableFuture.completedFuture(items))
        val users = PaginationResponse<UserSearchInfoDto>(false, 0, emptyList())
        `when`(engine.getSearchUser(eq(1L), eq("청바지"), any<Pageable>()))
            .thenReturn(CompletableFuture.completedFuture(users))

        stubQuestions("Find", findCount)
        stubQuestions("How", howCount)
        stubQuestions("Buy", 3)
        stubQuestions("Recommend", 3)
    }

    private fun stubQuestions(type: String, count: Int) {
        val questions = mutableListOf<QuestionSimpleResDto>()
        for (index in 0 until count) {
            questions.add(mock(QuestionSimpleResDto::class.java))
        }

        val page = PaginationResponse(false, 0, questions)
        `when`(engine.getSearchQuestion(eq(1L), eq("청바지"), eq(type), any<Pageable>()))
            .thenReturn(CompletableFuture.completedFuture(page))
    }
}
