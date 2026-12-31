package com.sluv.api.common.contract

import com.sluv.api.common.exception.GlobalExceptionHandler
import com.sluv.api.common.fixture.HttpJsonController
import com.sluv.api.common.fixture.HttpJsonRequest
import com.sluv.api.common.response.SuccessDataResponse
import jakarta.validation.Validator
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.web.bind.MethodArgumentNotValidException
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [HttpJsonController::class], properties = ["spring.jackson.use-jackson2-defaults=true"])
@AutoConfigureMockMvc(addFilters = false)
@Import(HttpJsonController::class, GlobalExceptionHandler::class)
@ActiveProfiles("test")
class HttpJsonContractTest {
    @Autowired lateinit var objectMapper: ObjectMapper
    @Autowired lateinit var validator: Validator
    @Autowired lateinit var mockMvc: MockMvc

    @Test fun serializesWrappedBooleanDateAndNullFields() {
        // given
        val request = objectMapper.readValue(VALID_JSON, HttpJsonRequest::class.java)
        // when
        val actual = wrappedJson(request)
        // then
        assertEquals(expectedSuccess(VALID_JSON), actual)
        assertTrue(actual.path("result").path("isVisible").asBoolean())
        assertEquals("2026-12-19T10:30:00", actual.path("result").path("scheduledAt").asString())
        assertTrue(actual.path("result").path("note").isNull)
    }

    @Test fun appliesDefaultsForMissingProperties() {
        // given
        val json = """{"name":"공지"}"""
        // when
        val request = objectMapper.readValue(json, HttpJsonRequest::class.java)
        // then
        val expected = """{"name":"공지","quantity":1,"isVisible":true,"scheduledAt":null,"note":null,"type":null}"""
        assertEquals(expectedSuccess(expected), wrappedJson(request))
        assertEquals(1, request.quantity)
        assertEquals(true, request.isVisible)
        assertNull(request.note)
    }

    @Test fun preservesExplicitNulls() {
        // given
        val json = """{"name":null,"quantity":null,"isVisible":null}"""
        // when
        val request = objectMapper.readValue(json, HttpJsonRequest::class.java)
        // then
        val expected = """{"name":null,"quantity":null,"isVisible":null,"scheduledAt":null,"note":null,"type":null}"""
        assertEquals(expectedSuccess(expected), wrappedJson(request))
        assertNull(request.name)
        assertNull(request.quantity)
        assertNull(request.isVisible)
    }

    @Test fun validatesFieldConstraints() {
        // given
        val request = objectMapper.readValue("""{"name":"","quantity":0}""", HttpJsonRequest::class.java)
        // when
        val violations = validator.validate(request)
        // then
        val paths = violations.map { violation -> violation.propertyPath.toString() }.toSet()
        assertEquals(setOf("name", "quantity"), paths)
    }

    @Test fun acceptsValidHttpRequest() {
        // given
        val json = VALID_JSON
        // when
        val result = submit(json)
        // then
        assertEquals(200, result.response.status)
        assertEquals(expectedSuccess(VALID_JSON), objectMapper.readTree(result.response.contentAsString))
        assertNull(result.resolvedException)
    }

    @Test fun preservesMalformedJsonError() {
        // given
        val json = "{"
        // when
        val result = submit(json)
        // then
        assertError(result, 400, 3001, HttpMessageNotReadableException::class.java)
    }

    @Test fun preservesUnknownEnumError() {
        // given
        val json = """{"name":"공지","type":"UNKNOWN"}"""
        // when
        val result = submit(json)
        // then
        assertError(result, 400, 3001, HttpMessageNotReadableException::class.java)
    }

    @Test fun preservesCurrentValidationError() {
        // given
        val json = """{"name":"","quantity":0}"""
        // when
        val result = submit(json)
        // then
        assertError(result, 500, 5000, MethodArgumentNotValidException::class.java)
    }

    private fun wrappedJson(request: HttpJsonRequest): JsonNode {
        val response = SuccessDataResponse.from(request)
        return objectMapper.valueToTree(response)
    }

    private fun expectedSuccess(result: String): JsonNode {
        return objectMapper.readTree("""{"isSuccess":true,"code":1000,"message":"요청성공.","result":$result}""")
    }

    private fun assertError(result: MvcResult, status: Int, code: Int, type: Class<*>) {
        val body = objectMapper.readTree(result.response.contentAsString)
        assertEquals(status, result.response.status)
        assertEquals(expectedError(code), body)
        assertEquals(type, result.resolvedException?.javaClass)
    }

    private fun expectedError(code: Int): JsonNode {
        val message = when (code) {
            3001 -> "잘못된 Enum 값 입니다."
            5000 -> "내부 서버 에러입니다."
            else -> throw IllegalArgumentException("Unexpected error code: $code")
        }
        return objectMapper.readTree("""{"isSuccess":false,"code":$code,"message":"$message"}""")
    }

    private fun submit(json: String): MvcResult {
        return mockMvc.perform(post("/_test/contracts/json").contentType(MediaType.APPLICATION_JSON).content(json))
            .andReturn()
    }

    companion object {
        private const val VALID_JSON = """
            {"name":"공지", "quantity":2, "isVisible":true,
             "scheduledAt":"2026-12-19T10:30:00", "note":null, "type":"ETC"}
        """
    }
}
