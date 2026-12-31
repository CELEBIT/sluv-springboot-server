package com.sluv.api.domain.brand.dto

import com.sluv.api.brand.controller.NewBrandController
import com.sluv.api.brand.dto.request.NewBrandPostRequest
import com.sluv.api.brand.dto.response.NewBrandPostResponse
import com.sluv.api.brand.service.NewBrandService
import com.sluv.domain.brand.entity.NewBrand
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [NewBrandController::class])
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class NewBrandContractTest {
    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockitoBean
    private lateinit var newBrandService: NewBrandService

    @Test
    fun readsRequestedBrandName() {
        // given
        val json = """{"newBrandName":"새 브랜드"}"""
        // when
        val request = objectMapper.readValue(json, NewBrandPostRequest::class.java)
        // then
        assertEquals("새 브랜드", request.newBrandName)
    }

    @Test
    fun preservesMissingNameAsNull() {
        // given
        val json = "{}"
        // when
        val request = objectMapper.readValue(json, NewBrandPostRequest::class.java)
        // then
        assertNull(request.newBrandName)
    }

    @Test
    fun writesCreatedBrandFields() {
        // given
        val brand = NewBrand.builder().id(7L).brandName("새 브랜드").build()
        // when
        val response = NewBrandPostResponse.from(brand)
        // then
        assertJson("""{"newBrandId":7,"newBrandName":"새 브랜드"}""", response)
    }

    @Test
    fun writesNullBrandFields() {
        // given
        val brand = NewBrand.builder().build()
        // when
        val response = NewBrandPostResponse.from(brand)
        // then
        assertJson("""{"newBrandId":null,"newBrandName":null}""", response)
    }

    private fun assertJson(expected: String, response: Any) {
        val actual = objectMapper.writeValueAsString(response)
        assertEquals(objectMapper.readTree(expected), objectMapper.readTree(actual))
    }
}
