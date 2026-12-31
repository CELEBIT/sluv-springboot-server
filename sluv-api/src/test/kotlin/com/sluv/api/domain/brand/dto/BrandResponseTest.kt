package com.sluv.api.domain.brand.dto

import com.sluv.api.brand.controller.BrandController
import com.sluv.api.brand.dto.response.BrandSearchResponse
import com.sluv.api.brand.service.BrandService
import com.sluv.domain.brand.entity.Brand
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [BrandController::class], properties = ["spring.jackson.use-jackson2-defaults=true"])
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class BrandResponseTest {
    @field:Autowired
    private lateinit var objectMapper: ObjectMapper

    @field:MockitoBean
    private lateinit var brandService: BrandService

    @Test
    @DisplayName("브랜드 응답은 원본의 모든 필드를 JSON으로 변환한다")
    fun preservesBrandFields() {
        // given
        val brand = Brand(7L, "나이키", "NIKE", "http://image.url/7")

        // when
        val response = BrandSearchResponse.from(brand)

        // then
        assertJson(response, """{"id":7,"brandKr":"나이키","brandEn":"NIKE","brandImgUrl":"http://image.url/7"}""")
    }

    @Test
    @DisplayName("브랜드 응답은 null ID와 이미지 필드를 누락하거나 치환하지 않는다")
    fun preservesNullableFields() {
        // given
        val brand = Brand.of("나이키", "NIKE", null)

        // when
        val response = BrandSearchResponse.from(brand)

        // then
        assertJson(response, """{"id":null,"brandKr":"나이키","brandEn":"NIKE","brandImgUrl":null}""")
    }

    @Test
    @DisplayName("비어 있는 브랜드 JSON은 기존 null 필드 응답으로 복원한다")
    fun preservesEmptyJsonDefaults() {
        // given
        val json = "{}"

        // when
        val response = objectMapper.readValue(json, BrandSearchResponse::class.java)

        // then
        assertJson(response, """{"id":null,"brandKr":null,"brandEn":null,"brandImgUrl":null}""")
    }

    private fun assertJson(response: BrandSearchResponse, expectedJson: String) {
        val responseJson = objectMapper.writeValueAsString(response)
        val actual = objectMapper.readTree(responseJson)
        val expected = objectMapper.readTree(expectedJson)

        assertThat(actual).isEqualTo(expected)
    }
}
