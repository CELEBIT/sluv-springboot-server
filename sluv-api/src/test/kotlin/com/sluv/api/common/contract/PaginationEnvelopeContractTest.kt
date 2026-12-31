package com.sluv.api.common.contract

import com.sluv.api.brand.controller.BrandController
import com.sluv.api.brand.service.BrandService
import com.sluv.api.common.response.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [BrandController::class])
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class PaginationEnvelopeContractTest {
    @Autowired lateinit var mapper: ObjectMapper
    @MockitoBean lateinit var service: BrandService

    @Test fun paginationRetainsMetadataAndMutableContent() {
        // given
        val page = PageImpl(listOf("a"), PageRequest.of(1, 1), 3)
        val response = PaginationResponse.of(page, listOf("b"))
        // when
        response.content = listOf("c")
        // then
        assertEquals(1, response.page)
        assertEquals(true, response.hasNext)
        assertEquals(listOf("c"), response.content)
    }

    @Test fun paginationUsesValueEquality() {
        // given
        val left = PaginationResponse(true, 1, listOf("a"))
        val right = PaginationResponse(true, 1, listOf("a"))
        // when
        val same = left == right
        // then
        assertTrue(same)
        assertEquals(left.hashCode(), right.hashCode())
        assertEquals("PaginationResponse(hasNext=true, page=1, content=[a])", left.toString())
    }

    @Test fun countResponseKeepsInheritedFields() {
        // given
        val response = PaginationCountResponse(false, 0, listOf("a"), 1L)
        // when
        val json = mapper.readTree(mapper.writeValueAsString(response))
        // then
        assertEquals(1L, json.get("countNum").asLong())
        assertEquals("a", json.get("content").get(0).asString())
        assertFalse(json.get("hasNext").asBoolean())
    }

    @Test fun subclassKeepsBaseEqualityAndMutableMetadata() {
        // given
        val base = PaginationResponse(true, 1, listOf("a"))
        val counted = PaginationCountResponse(true, 1, listOf("a"), 2L)
        // when
        val same = base == counted && counted == base
        // then
        assertTrue(same)
        assertEquals(base.hashCode(), counted.hashCode())
        counted.page = 2
        assertNotEquals(base, counted)
    }

    @Test fun emptyPaginationRetainsNullFields() {
        // given
        val response = PaginationResponse<String>()
        // when
        val json = mapper.readTree(mapper.writeValueAsString(response))
        // then
        assertTrue(json.get("hasNext").isNull)
        assertTrue(json.get("page").isNull)
        assertTrue(json.get("content").isNull)
    }
}
