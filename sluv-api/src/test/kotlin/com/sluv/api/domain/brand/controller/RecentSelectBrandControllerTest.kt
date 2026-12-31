package com.sluv.api.domain.brand.controller

import org.mockito.Mockito.`when`

import com.sluv.api.brand.controller.RecentSelectBrandController
import com.sluv.api.brand.dto.request.RecentSelectBrandRequest
import com.sluv.api.brand.dto.response.RecentSelectBrandResponse
import com.sluv.api.brand.service.RecentSelectBrandService
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.RecentSelectBrand
import com.sluv.domain.user.entity.User
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doNothing
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [RecentSelectBrandController::class])
@ActiveProfiles("test")
class RecentSelectBrandControllerTest {
    @field:Autowired
    private lateinit var mockMvc: MockMvc

    @field:MockitoBean
    private lateinit var recentSelectBrandService: RecentSelectBrandService

    @field:Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    @DisplayName("최근 선택한 브랜드 조회")
    @WithMockUser("1")
    fun getRecentSelectBrandTest() {
        // given
        val brand = Brand.of("나이키", "NIKE", "http://image.url")
        val recentBrand = createRecentBrand(brand)
        val response = RecentSelectBrandResponse.from(recentBrand)
        val responses = listOf(response)
        `when`(recentSelectBrandService.findRecentSelectBrand(1L)).thenReturn(responses)

        // when
        mockMvc.perform(get("/app/brand/recent").contentType(MediaType.APPLICATION_JSON))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result[0].brandName").value("나이키"))
            .andExpect(jsonPath("$.result[0].brandImgUrl").value("http://image.url"))
    }

    @Test
    @DisplayName("최근 선택한 브랜드 등록")
    @WithMockUser("1")
    fun postRecentSelectBrandTest() {
        // given
        val request = RecentSelectBrandRequest(1L, null)
        doNothing().`when`(recentSelectBrandService).postRecentSelectBrand(eq(1L), any<RecentSelectBrandRequest>())

        // when
        mockMvc.perform(
            post("/app/brand/recent")
                .content(objectMapper.writeValueAsString(request))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON),
        )
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
    }

    @Test
    @DisplayName("최근 선택한 브랜드 모두 삭제")
    @WithMockUser("1")
    fun deleteAllRecentSelectBrandTest() {
        // given
        doNothing().`when`(recentSelectBrandService).deleteAllRecentSelectBrand(eq(1L))

        // when
        mockMvc.perform(delete("/app/brand/recent").with(csrf()).contentType(MediaType.APPLICATION_JSON))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
    }

    @Test
    @DisplayName("최근 선택한 브랜드 선택 삭제")
    @WithMockUser("1")
    fun deleteRecentSelectBrandTest() {
        // given
        doNothing().`when`(recentSelectBrandService).deleteRecentSelectBrand(1L, 1L, "Y")

        // when
        mockMvc.perform(
            delete("/app/brand/recent/{brandId}", 1L)
                .with(csrf())
                .queryParam("flag", "Y")
                .contentType(MediaType.APPLICATION_JSON),
        )
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
    }

    private fun createRecentBrand(brand: Brand): RecentSelectBrand {
        return RecentSelectBrand.builder()
            .user(mock(User::class.java))
            .brand(brand)
            .build()
    }
}
