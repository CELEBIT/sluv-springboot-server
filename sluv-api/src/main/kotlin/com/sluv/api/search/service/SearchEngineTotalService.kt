package com.sluv.api.search.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.search.dto.response.SearchTotalResDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.search.dto.SearchFilterReqDto
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SearchEngineTotalService(
    private val searchEngineService: SearchEngineService,
    private val searchService: SearchService
) {
    @Transactional
    @Throws(ExecutionException::class, InterruptedException::class)
    fun getSearchTotal(userId: Long?, keyword: String): SearchTotalResDto {
        val itemPage = PageRequest.of(0, 9)
        val filter = SearchFilterReqDto.builder().build()
        val items = searchEngineService.getSearchItem(userId, keyword, filter, itemPage)
        val questions = startQuestionSearches(userId, keyword)
        val userPage = PageRequest.of(0, 10)
        val users = searchEngineService.getSearchUser(userId, keyword, userPage)

        CompletableFuture.allOf(items, *questions.toTypedArray(), users).join()
        val questionContent = combineQuestionResults(questions)
        val itemContent = items.get().content
        val userContent = users.get().content

        searchService.postRecentSearch(userId, keyword)
        searchService.postSearchData(keyword)

        return SearchTotalResDto.of(itemContent, questionContent, userContent)
    }

    private fun startQuestionSearches(userId: Long?, keyword: String):
        List<CompletableFuture<PaginationResponse<QuestionSimpleResDto>>> {
        val pageable = PageRequest.of(0, 4)
        val find = searchEngineService.getSearchQuestion(userId, keyword, "Find", pageable)
        val how = searchEngineService.getSearchQuestion(userId, keyword, "How", pageable)
        val buy = searchEngineService.getSearchQuestion(userId, keyword, "Buy", pageable)
        val recommend = searchEngineService.getSearchQuestion(userId, keyword, "Recommend", pageable)

        return listOf(find, how, buy, recommend)
    }

    private fun combineQuestionResults(searches: List<CompletableFuture<PaginationResponse<QuestionSimpleResDto>>>):
        List<QuestionSimpleResDto> {
        val findResponse = searches[0].get()
        val findResults = findResponse.content ?: throw NullPointerException()
        val withHow = appendWhenShort(findResults, searches[1])
        val withBuy = appendWhenShort(withHow, searches[2])

        return appendWhenShort(withBuy, searches[3])
    }

    private fun appendWhenShort(current: List<QuestionSimpleResDto>, next: CompletableFuture<PaginationResponse<QuestionSimpleResDto>>): List<QuestionSimpleResDto> {
        if (current.size >= 4) {
            return current
        }

        val nextResponse = next.get()
        val nextContent = nextResponse.content ?: throw NullPointerException()

        return (current.asSequence() + nextContent.asSequence()).toUnmodifiableList()
    }
}
