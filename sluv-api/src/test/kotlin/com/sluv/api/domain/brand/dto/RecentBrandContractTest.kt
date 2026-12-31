package com.sluv.api.domain.brand.dto

import com.sluv.api.brand.controller.RecentSelectBrandController
import com.sluv.api.brand.dto.request.RecentSelectBrandRequest
import com.sluv.api.brand.dto.response.RecentSelectBrandResponse
import com.sluv.api.brand.service.RecentSelectBrandService
import com.sluv.domain.brand.entity.Brand
import com.sluv.domain.brand.entity.NewBrand
import com.sluv.domain.brand.entity.RecentSelectBrand
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [RecentSelectBrandController::class], properties = ["spring.jackson.use-jackson2-defaults=true"])
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class RecentBrandContractTest {
    @field:Autowired
    private lateinit var objectMapper: ObjectMapper

    @field:MockitoBean
    private lateinit var recentSelectBrandService: RecentSelectBrandService

    @Test
    @DisplayName("최근 브랜드 요청은 누락된 선택 ID를 null로 유지한다")
    fun preservesMissingOptionalId() {
        // given
        val json = """{"brandId":7}"""

        // when
        val request = objectMapper.readValue(json, RecentSelectBrandRequest::class.java)

        // then
        assertThat(request.brandId).isEqualTo(7L)
        assertThat(request.newBrandId).isNull()
    }

    @Test
    @DisplayName("비어 있는 최근 브랜드 요청은 두 ID를 null로 유지한다")
    fun preservesEmptyRequest() {
        // given
        val json = "{}"

        // when
        val request = objectMapper.readValue(json, RecentSelectBrandRequest::class.java)

        // then
        assertThat(request.brandId).isNull()
        assertThat(request.newBrandId).isNull()
    }

    @Test
    @DisplayName("최근 기존 브랜드 응답의 필드와 Y 플래그를 유지한다")
    fun preservesExistingBrandResponse() {
        // given
        val brand = Brand(7L, "나이키", "NIKE", "http://image.url/7")
        val recentBrand = RecentSelectBrand.toEntity(brand, null, null)

        // when
        val response = RecentSelectBrandResponse.from(recentBrand)

        // then
        assertJson(response, """{"id":7,"brandName":"나이키","brandImgUrl":"http://image.url/7","flag":"Y"}""")
    }

    @Test
    @DisplayName("최근 신규 브랜드 응답의 null 이미지와 N 플래그를 유지한다")
    fun preservesNewBrandResponse() {
        // given
        val brand = NewBrand.builder().id(8L).brandName("새브랜드").build()
        val recentBrand = RecentSelectBrand.toEntity(null, brand, null)

        // when
        val response = RecentSelectBrandResponse.from(recentBrand)

        // then
        assertJson(response, """{"id":8,"brandName":"새브랜드","brandImgUrl":null,"flag":"N"}""")
    }

    private fun assertJson(response: RecentSelectBrandResponse, expected: String) {
        val actual = objectMapper.writeValueAsString(response)
        assertThat(objectMapper.readTree(actual)).isEqualTo(objectMapper.readTree(expected))
    }
}
