package com.sluv.api.domain.search

import org.mockito.Mockito.`when`

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.search.controller.SearchController
import com.sluv.api.search.dto.response.RecentSearchChipResDto
import com.sluv.api.search.dto.response.SearchItemCountResDto
import com.sluv.api.search.dto.response.SearchKeywordResDto
import com.sluv.api.search.service.SearchEngineService
import com.sluv.api.search.service.SearchEngineTotalService
import com.sluv.api.search.service.SearchService
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.search.dto.SearchFilterReqDto
import java.util.concurrent.CompletableFuture
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.isNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(controllers = [SearchController::class])
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@WithMockUser("1")
class SearchControllerTest {
    @Autowired
    private lateinit var mvc: MockMvc
    @MockitoBean
    private lateinit var searchService: SearchService
    @MockitoBean
    private lateinit var engine: SearchEngineService
    @MockitoBean
    private lateinit var total: SearchEngineTotalService

    @Test
    fun recentSearchEnvelope() {
        // given
        `when`(searchService.getRecentSearch(1L)).thenReturn(listOf(RecentSearchChipResDto.from("coat")))
        // when
        mvc.perform(get("/app/search/recentSearch"))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result[0].keyword").value("coat"))
    }

    @Test
    fun keywordPagination() {
        // given
        val response = PaginationResponse(false, 2, listOf(SearchKeywordResDto.from("coat")))
        `when`(searchService.getSearchKeyword(eq("coat"), any<Pageable>())).thenReturn(response)
        // when
        mvc.perform(get("/app/search/keyword").param("keyword", "coat").param("page", "2").param("size", "4"))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.page").value(2))
            .andExpect(jsonPath("$.result.content[0].keyword").value("coat"))
        verify(searchService).getSearchKeyword("coat", PageRequest.of(2, 4))
    }

    @Test
    fun itemCountMapping() {
        // given
        `when`(engine.getSearchItemCount(eq("coat"), any<SearchFilterReqDto>())).thenReturn(SearchItemCountResDto.from(3L))
        // when
        mvc.perform(get("/app/search/item/count").param("keyword", "coat"))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.itemCount").value(3))
    }

    @Test
    fun optionalQuestionType() {
        // given
        val response = PaginationResponse<QuestionSimpleResDto>(false, 0, emptyList())
        `when`(engine.getSearchQuestion(eq(1L), eq("coat"), isNull(), any<Pageable>()))
            .thenReturn(CompletableFuture.completedFuture(response))
        // when
        mvc.perform(get("/app/search/question").param("keyword", "coat"))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result.content").isEmpty())
        verify(engine).getSearchQuestion(eq(1L), eq("coat"), isNull(), any<Pageable>())
    }

    @Test
    fun missingKeywordKeepsLegacyError() {
        // given
        val path = "/app/search/keyword"
        // when
        mvc.perform(get(path))
            // then
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.code").value(5000))
        verifyNoInteractions(searchService)
    }

    @Test
    fun deletesOneRecentKeyword() {
        // given
        val keyword = "coat"
        // when
        mvc.perform(delete("/app/search/recentSearch").param("keyword", keyword))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
        verify(searchService).deleteSearchKeyword(1L, keyword)
    }
}
