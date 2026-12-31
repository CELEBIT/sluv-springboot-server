package com.sluv.api.search.service

import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.item.dto.response.ItemKeywordSearchResDto
import com.sluv.api.search.dto.response.RecentSearchChipResDto
import com.sluv.api.search.dto.response.SearchKeywordResDto
import com.sluv.api.search.dto.response.SearchKeywordTotalResDto
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.search.service.RecentSearchDomainService
import com.sluv.domain.search.service.SearchDataDomainService
import com.sluv.domain.search.service.SearchRankDomainService
import com.sluv.domain.user.service.UserDomainService
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SearchService(
    private val recentSearchDomainService: RecentSearchDomainService,
    private val searchRankDomainService: SearchRankDomainService,
    private val searchDataDomainService: SearchDataDomainService,
    private val celebDomainService: CelebDomainService,
    private val brandDomainService: BrandDomainService,
    private val itemDomainService: ItemDomainService,
    private val userDomainService: UserDomainService
) {
    @Transactional(readOnly = true)
    fun getRecentSearch(userId: Long?): List<RecentSearchChipResDto> {
        val user = userDomainService.findById(userId)
        val recentSearches = recentSearchDomainService.getRecentSearch(user)

        return recentSearches.asSequence().map { RecentSearchChipResDto.from(it.searchWord) }.toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getSearchRank(): List<SearchKeywordResDto> {
        val searchRanks = searchRankDomainService.findAllByOrderBySearchCountDesc()

        return searchRanks.asSequence().map { SearchKeywordResDto.from(it.searchWord) }.toUnmodifiableList()
    }

    @Transactional(readOnly = true)
    fun getSearchKeyword(keyword: String?, pageable: Pageable?): PaginationResponse<SearchKeywordResDto> {
        val searchPage = searchDataDomainService.getSearchKeyword(keyword, pageable)
        val content = searchPage.asSequence().map { SearchKeywordResDto.from(it.searchWord) }.toUnmodifiableList()

        return PaginationResponse.of(searchPage, content)
    }

    @Async
    @Transactional
    fun postRecentSearch(userId: Long?, keyword: String?) {
        val user = userDomainService.findById(userId)
        val searchWord = keyword ?: throw NullPointerException()
        val hasSearchWord = searchWord.isNotEmpty() && searchWord.isNotBlank()

        if (hasSearchWord) {
            log.info("Post RecentSearch -> User: {}, Keyword: {}", user.id, keyword)
            recentSearchDomainService.saveRecentSearch(user, keyword)
        }
    }

    @Async
    @Transactional
    fun postSearchData(keyword: String) {
        val hasSearchWord = keyword.isNotEmpty() && keyword.isNotBlank()

        if (hasSearchWord) {
            log.info("Post SearchData -> Keyword: {}", keyword)
            searchDataDomainService.saveSearchData(keyword)
        }
    }

    @Transactional
    fun deleteSearchKeyword(userId: Long?, keyword: String?) {
        log.info("Delete {}'s Recent Search Keyword: {} ", userId, keyword)
        recentSearchDomainService.deleteByUserIdAndSearchWord(userId, keyword)
    }

    @Transactional
    fun deleteAllSearchKeyword(userId: Long?) {
        log.info("Delete {}'s All Recent Search Keyword", userId)
        recentSearchDomainService.deleteAllByUserId(userId)
    }

    @Transactional(readOnly = true)
    fun getAllDateByKeyword(userId: Long?, keyword: String?): SearchKeywordTotalResDto {
        val pageable = PageRequest.of(0, 5)
        val celebs = celebDomainService.getCelebByContainKeyword(keyword, pageable)
        val celebResponses = celebs.asSequence().map { CelebSearchResponse.from(it) }.toUnmodifiableList()
        val brands = brandDomainService.getBrandContainKeyword(keyword)
        val brandResponses = brands.asSequence().map { BrandSearchResponse.from(it) }.toUnmodifiableList()
        val items = itemDomainService.getItemContainKeyword(keyword)
        val itemResponses = items.asSequence().map { ItemKeywordSearchResDto.from(it) }.toUnmodifiableList()

        return SearchKeywordTotalResDto.of(celebResponses, brandResponses, itemResponses)
    }

    companion object {
        private val log = LoggerFactory.getLogger(SearchService::class.java)
    }
}
