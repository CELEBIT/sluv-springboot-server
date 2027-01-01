package com.sluv.admin.catalog

import com.sluv.admin.brand.dto.response.BrandPageResponse
import com.sluv.admin.brand.service.BrandService
import com.sluv.admin.brand.service.NewBrandService
import com.sluv.admin.celeb.dto.response.CelebCategoryResponse
import com.sluv.admin.celeb.dto.response.CelebPageResponse
import com.sluv.admin.celeb.service.CelebCategoryService
import com.sluv.admin.celeb.service.CelebService
import com.sluv.admin.celeb.service.NewCelebService
import com.sluv.admin.config.security.SpringSecurityConfig
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest
@ContextConfiguration(classes = [CatalogQueryController::class, SpringSecurityConfig::class])
class CatalogQueryControllerTest {
    @field:Autowired private lateinit var mvc: MockMvc
    @field:MockitoBean private lateinit var brands: BrandService
    @field:MockitoBean private lateinit var newBrands: NewBrandService
    @field:MockitoBean private lateinit var celebs: CelebService
    @field:MockitoBean private lateinit var newCelebs: NewCelebService
    @field:MockitoBean private lateinit var categories: CelebCategoryService
    @field:MockitoBean private lateinit var users: UserDetailsService

    @Test
    fun anonymousCannotQueryCatalog() {
        // given: 비인증 요청
        // when
        val result = mvc.perform(get("/backoffice/catalog/brand"))
        // then
        result.andExpect(status().isUnauthorized())
        verifyNoInteractions(brands)
    }

    @Test
    @WithMockUser
    fun blankKeywordBecomesUnfilteredAndPageIsOneBased() {
        // given
        whenever(brands.findAllBrandResponsePage(null, 1)).thenReturn(BrandPageResponse.of(0, 0, emptyList()))
        // when
        val result = mvc.perform(get("/backoffice/catalog/brand").param("keyword", "  "))
        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$.pageNumber").value(1))
            .andExpect(jsonPath("$.content").isEmpty())
        verify(brands).findAllBrandResponsePage(null, 1)
    }

    @Test
    @WithMockUser
    fun trimmedKeywordAndPageReachExistingService() {
        // given
        whenever(celebs.findAllCelebResponsePage("test", 2)).thenReturn(CelebPageResponse.of(1, 3, emptyList()))
        // when
        val result = mvc.perform(get("/backoffice/catalog/celeb").param("keyword", " test ").param("page", "2"))
        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$.pageNumber").value(2))
        verify(celebs).findAllCelebResponsePage("test", 2)
    }

    @Test
    @WithMockUser
    fun invalidPagesFailBeforeQuerying() {
        // given: 0 페이지
        // when
        val result = mvc.perform(get("/backoffice/catalog/brand").param("page", "0"))
        // then
        result.andExpect(status().isBadRequest())
        verifyNoInteractions(brands)
    }

    @Test
    @WithMockUser
    fun categoriesKeepExistingSpecialOptionsWithoutMutatingServiceList() {
        // given
        val source = mutableListOf<CelebCategoryResponse>()
        whenever(categories.findAllAvailableCategory()).thenReturn(source)
        // when
        val result = mvc.perform(get("/backoffice/catalog/celeb-categories"))
        // then
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].celebCategoryId").value(5))
            .andExpect(jsonPath("$[1].celebCategoryId").value(6))
        assertTrue(source.isEmpty())
    }
}
