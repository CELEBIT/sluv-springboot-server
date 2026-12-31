package com.sluv.api.domain.brand.controller

import org.mockito.Mockito.`when`

import com.sluv.api.brand.controller.NewBrandController
import com.sluv.api.brand.dto.request.NewBrandPostRequest
import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.api.brand.service.NewBrandService
import com.sluv.domain.brand.entity.NewBrand
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [NewBrandController::class])
@ActiveProfiles("test")
class NewBrandControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var newBrandService: NewBrandService

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    @DisplayName("뉴브랜드 등록")
    @WithMockUser("1")
    fun postNewBrandTest() {
        // given
        val request = NewBrandPostRequest("뉴브랜드")
        val newBrand = NewBrand.builder().id(1L).brandName("뉴브랜드").build()
        val response = NewBrandPostResponse.from(newBrand)
        `when`(newBrandService.postNewBrand(any<NewBrandPostRequest>())).thenReturn(response)

        // when
        mockMvc.perform(post("/app/newBrand")
            .content(objectMapper.writeValueAsString(request))
            .with(csrf()).contentType(MediaType.APPLICATION_JSON))
            // then
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isSuccess").value(true))
            .andExpect(jsonPath("$.result.newBrandName").value("뉴브랜드"))
    }
}
