package com.sluv.api.config

import com.sluv.api.brand.controller.BrandController
import com.sluv.api.brand.controller.RecentSelectBrandController
import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.service.BrandService
import com.sluv.api.brand.service.RecentSelectBrandService
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.config.security.CorsConfig
import com.sluv.api.config.security.SpringSecurityConfig
import com.sluv.api.config.security.filter.CustomAuthenticationEntryPoint
import com.sluv.common.jwt.JwtProvider
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.Pageable
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@WebMvcTest(controllers = [BrandController::class, RecentSelectBrandController::class])
@Import(SpringSecurityConfig::class, CorsConfig::class, CustomAuthenticationEntryPoint::class)
@ActiveProfiles("test")
@TestPropertySource(properties = ["swagger.user=test-user", "swagger.password=test-password"])
class SecurityRouteContractTest {
    @Autowired
    private lateinit var mvc: MockMvc
    @MockitoBean
    private lateinit var brands: BrandService
    @MockitoBean
    private lateinit var recent: RecentSelectBrandService
    @MockitoBean
    private lateinit var jwtProvider: JwtProvider

    @Test
    fun publicGetNeedsNoAuthentication() {
        // given
        val response = PaginationResponse<BrandSearchResponse>(false, 0, emptyList())
        `when`(brands.findAllBrand(eq("coat"), any<Pageable>())).thenReturn(response)
        // when
        mvc.perform(get("/app/brand/search").param("brandName", "coat"))
            // then
            .andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true))
    }

    @Test
    fun protectedDeleteRejectsMissingToken() {
        // given
        val path = "/app/brand/recent"
        // when
        mvc.perform(delete(path))
            // then
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value(4000))
        verifyNoInteractions(recent)
    }

    @Test
    @WithMockUser("1")
    fun authenticatedDeleteNeedsNoCsrfToken() {
        // given
        val path = "/app/brand/recent"
        // when
        mvc.perform(delete(path))
            // then
            .andExpect(status().isOk()).andExpect(jsonPath("$.isSuccess").value(true))
        verify(recent).deleteAllRecentSelectBrand(1L)
    }

    @Test
    fun swaggerRequiresBasicAuthentication() {
        // given
        val path = "/v3/api-docs"
        // when
        mvc.perform(get(path))
            // then
            .andExpect(status().isUnauthorized()).andExpect(header().exists("WWW-Authenticate"))
    }
}
