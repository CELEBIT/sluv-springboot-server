package com.sluv.api.search.controller

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.search.dto.response.RecentSearchChipResDto
import com.sluv.api.search.dto.response.SearchItemCountResDto
import com.sluv.api.search.dto.response.SearchKeywordResDto
import com.sluv.api.search.dto.response.SearchKeywordTotalResDto
import com.sluv.api.search.dto.response.SearchTotalResDto
import com.sluv.api.search.service.SearchEngineService
import com.sluv.api.search.service.SearchEngineTotalService
import com.sluv.api.search.service.SearchService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.search.dto.SearchFilterReqDto
import com.sluv.domain.user.dto.UserSearchInfoDto
import io.swagger.v3.oas.annotations.Operation
import java.util.concurrent.ExecutionException
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/search")
class SearchController(
    private val searchService: SearchService,
    private val searchEngineService: SearchEngineService,
    private val searchEngineTotalService: SearchEngineTotalService
) {

    @Operation(
        summary = "*Item 검색",
        description = "Keyword로 Item 검색 with ElasticSearch \n\n- Pagination 적용\n- User Id Token 필요\n  -> Scrap 여부 판단을 위해 필요\n"
    )
    @GetMapping("/item")
    @Throws(ExecutionException::class, InterruptedException::class)
    fun searchItem(@CurrentUserId userId: Long?, @RequestParam("keyword") keyword: String, dto: SearchFilterReqDto, pageable: Pageable): ResponseEntity<SuccessDataResponse<PaginationResponse<ItemSimpleDto>>> {
        val response = searchEngineService.getSearchItem(userId, keyword, dto, pageable).get()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*Question 검색",
        description = "Keyword로 Question 검색 with ElasticSearch \n\n- Pagination 적용\n- User Id Token 필요\n  -> 필요 없지만 일관성을 위해 필요 \n\n- qtype : [Buy, Find, How, Recommend] \n\n    -> 전체검색 시 qtype = null\n"
    )
    @GetMapping("/question")
    @Throws(ExecutionException::class, InterruptedException::class)
    fun searchQuestion(@CurrentUserId userId: Long?, @RequestParam("keyword") keyword: String, @RequestParam("qtype") qType: String?, pageable: Pageable): ResponseEntity<SuccessDataResponse<PaginationResponse<QuestionSimpleResDto>>> {
        val response = searchEngineService.getSearchQuestion(userId, keyword, qType, pageable).get()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*User 검색",
        description = "Keyword로 User 검색 with ElasticSearch \n\n- Pagination 적용\n- User Id Token 필요\n  -> 팔로우 여부 판단을 위해 필요\n"
    )
    @GetMapping("/user")
    @Throws(ExecutionException::class, InterruptedException::class)
    fun searchUser(@CurrentUserId userId: Long?, @RequestParam("keyword") keyword: String, pageable: Pageable):
        ResponseEntity<SuccessDataResponse<PaginationResponse<UserSearchInfoDto>>> {
        val response = searchEngineService.getSearchUser(userId, keyword, pageable).get()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*Total 검색",
        description = "Keyword로 Total 검색 with ElasticSearch \n\n- Pagination 적용\n- User Id Token 필요\n  -> Item Scrap 여부, User 팔로우 여부를 판단하기 위해 필요\n"
    )
    @GetMapping("/total")
    @Throws(ExecutionException::class, InterruptedException::class)
    fun searchTotal(@CurrentUserId userId: Long?, @RequestParam("keyword") keyword: String):
        ResponseEntity<SuccessDataResponse<SearchTotalResDto>> {
        val response = searchEngineTotalService.getSearchTotal(userId, keyword)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "필터링 조건에 따른 아이템 개수 조회",
        description = "필터링 조건에 맞는 아이템 개수를 조회하는 기능 \n\nUser Id Token 필요\n"
    )
    @GetMapping("/item/count")
    fun searchItemCount(@RequestParam("keyword") keyword: String, dto: SearchFilterReqDto):
        ResponseEntity<SuccessDataResponse<SearchItemCountResDto>> {
        val response = searchEngineService.getSearchItemCount(keyword, dto)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "최근 검색어 조회",
        description = "유저에 따른 최근 검색어 조회 API\n\nUser Id Token 필요\n"
    )
    @GetMapping("/recentSearch")
    fun getRecentSearch(@CurrentUserId userId: Long?):
        ResponseEntity<SuccessDataResponse<List<RecentSearchChipResDto>>> {
        val response = searchService.getRecentSearch(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "인기 검색어 조회",
        description = "인기 검색어 조회\n\n한번에 12개를 모두 조회.\n\nScheduler에 의해 12개를 업데이트\n"
    )
    @GetMapping("/searchRank")
    fun getRecentSearch(): ResponseEntity<SuccessDataResponse<List<SearchKeywordResDto>>> {
        val response = searchService.getSearchRank()
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "Keyword 자동 완성",
        description = "Search Data에 있는 것을 기반으로 자동완성 검색.\n\nPagination 적용\n"
    )
    @GetMapping("/keyword")
    fun getSearchKeyword(@RequestParam("keyword") keyword: String, pageable: Pageable):
        ResponseEntity<SuccessDataResponse<PaginationResponse<SearchKeywordResDto>>> {
        val response = searchService.getSearchKeyword(keyword, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @Operation(
        summary = "*최근 검색어 삭제 ",
        description = "현재 유저의 최근 검색어 삭제 API.\n\nUser Id Token 필요\n"
    )
    @DeleteMapping("/recentSearch")
    fun deleteRecentSearch(@CurrentUserId userId: Long?, @RequestParam keyword: String):
        ResponseEntity<SuccessResponse> {
        searchService.deleteSearchKeyword(userId, keyword)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(
        summary = "*최근 검색어 모두 삭제 ",
        description = "현재 유저의 최근 검색어를 모두 삭제하는 API.\n\nUser Id Token 필요\n"
    )
    @DeleteMapping("/recentSearch/all")
    fun deleteAllRecentSearch(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        searchService.deleteAllSearchKeyword(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @Operation(summary = "*검색어 기준 브랜드, 셀럽, 아이템 검색 ", description = "각 5개씩")
    @GetMapping("/allData")
    fun getAllDateByKeyword(@CurrentUserId userId: Long?, @RequestParam("keyword") keyword: String):
        ResponseEntity<SuccessDataResponse<SearchKeywordTotalResDto>> {
        val response = searchService.getAllDateByKeyword(userId, keyword)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }
}
