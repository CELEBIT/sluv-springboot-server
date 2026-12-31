package com.sluv.api.domain.brand.controller

import org.mockito.Mockito.`when`

import com.sluv.api.brand.controller.BrandController
import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.service.BrandService
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.brand.entity.Brand
import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.Mockito.verifyNoInteractions
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(controllers = [BrandController::class])
@ActiveProfiles("test")
class BrandControllerTest {
    @field:Autowired
    private lateinit var mockMvc: MockMvc

    @field:MockitoBean
    private lateinit var brandService: BrandService

    @Test
    @DisplayName("브랜드 검색")
    @WithMockUser("1")
    fun getBrandSearchTest() {
        // given
        val searchKeyword = "나"
        val brandKrName = "나이키"
        val brandEnName = "NIKE"
        val brandImageUrl = "http://image.url"
        val pageable = PageRequest.of(0, 1)
        val brand = Brand.of(brandKrName, brandEnName, brandImageUrl)
        stubSearchResponse(searchKeyword, pageable, brand)

        // when
        mockMvc.perform(searchRequest(searchKeyword, pageable))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result.content[0].brandKr").value(brandKrName))
            .andExpect(jsonPath("$.result.content[0].brandEn").value(brandEnName))
            .andExpect(jsonPath("$.result.content[0].brandImgUrl").value(brandImageUrl))
    }

    @Test
    @DisplayName("Top 10 브랜드 검색")
    @WithMockUser("1")
    fun getTopBrandTest() {
        // given
        val content = createTopBrandResponses()
        `when`(brandService.findTopBrand()).thenReturn(content)

        // when
        mockMvc.perform(get("/app/brand/top").contentType(MediaType.APPLICATION_JSON))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result", hasSize<Any>(10)))
    }

    @Test
    @DisplayName("필수 브랜드 검색어가 없으면 기존 오류 응답을 유지한다")
    @WithMockUser("1")
    fun rejectsMissingBrandNameTest() {
        // given: brandName 파라미터 없는 요청

        // when
        mockMvc.perform(get("/app/brand/search"))
            // then
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.isSuccess").value(false))
            .andExpect(jsonPath("$.code").value(5000))
        verifyNoInteractions(brandService)
    }

    private fun searchRequest(keyword: String, pageable: PageRequest): MockHttpServletRequestBuilder {
        return get("/app/brand/search")
            .param("brandName", keyword)
            .param("size", pageable.pageSize.toString())
            .param("page", pageable.pageNumber.toString())
            .contentType(MediaType.APPLICATION_JSON)
    }

    private fun stubSearchResponse(keyword: String, pageable: PageRequest, brand: Brand) {
        val content = listOf(brand)
        val brandPage = PageImpl(content, pageable, content.size.toLong())
        val responseDto = BrandSearchResponse.from(brand)
        val responseDtos = listOf(responseDto)
        val response = PaginationResponse.of(brandPage, responseDtos)
        `when`(brandService.findAllBrand(keyword, pageable)).thenReturn(response)
    }

    private fun createTopBrandResponses(): List<BrandSearchResponse> {
        val content = ArrayList<BrandSearchResponse>()
        for (index in 1..10) {
            val brand = Brand.of("나이키$index", "NIKE$index", "http://image.url")
            content.add(BrandSearchResponse.from(brand))
        }

        return content
    }
}
