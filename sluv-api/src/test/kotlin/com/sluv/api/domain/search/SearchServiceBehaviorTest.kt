package com.sluv.api.domain.search

import com.sluv.api.search.service.SearchService
import com.sluv.domain.brand.service.BrandDomainService
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.search.service.RecentSearchDomainService
import com.sluv.domain.search.service.SearchDataDomainService
import com.sluv.domain.search.service.SearchRankDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.service.UserDomainService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*

class SearchServiceBehaviorTest {
    private val recent = mock(RecentSearchDomainService::class.java)
    private val data = mock(SearchDataDomainService::class.java)
    private val userService = mock(UserDomainService::class.java)
    private val service = SearchService(recent, mock(SearchRankDomainService::class.java), data,
        mock(CelebDomainService::class.java), mock(BrandDomainService::class.java),
        mock(ItemDomainService::class.java), userService)

    @Test
    fun ignoresBlankSearchData() {
        // given
        val keyword = "  "
        // when
        service.postSearchData(keyword)
        // then
        verifyNoInteractions(data)
    }

    @Test
    fun savesNonBlankSearchDataWithoutTrimming() {
        // given
        val keyword = " 청바지 "
        // when
        service.postSearchData(keyword)
        // then
        verify(data).saveSearchData(keyword)
    }

    @Test
    fun looksUpUserButDoesNotSaveBlankRecentSearch() {
        // given
        val user = User.builder().id(1L).build()
        `when`(userService.findById(1L)).thenReturn(user)
        // when
        service.postRecentSearch(1L, "")
        // then
        verify(userService).findById(1L)
        verifyNoInteractions(recent)
    }

    @Test
    fun deletesExactRecentKeyword() {
        // given
        val keyword = "청바지"
        // when
        service.deleteSearchKeyword(1L, keyword)
        // then
        verify(recent).deleteByUserIdAndSearchWord(1L, keyword)
    }
}
