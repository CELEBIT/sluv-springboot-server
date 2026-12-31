package com.sluv.api.domain.closet.dto

import com.sluv.api.closet.dto.request.ClosetItemSelectRequest
import com.sluv.api.closet.dto.request.ClosetRequest
import com.sluv.api.closet.dto.response.ClosetDetailResponse
import com.sluv.api.closet.dto.response.ClosetListCountResponse
import com.sluv.api.closet.dto.response.ClosetNameCheckResponse
import com.sluv.api.closet.dto.response.ClosetResponse
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetColor
import com.sluv.domain.closet.enums.ClosetStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class ClosetDtoJsonTest {
    private val mapper = JsonMapper.builder().addModule(KotlinModule.Builder().build()).build()

    @ParameterizedTest(name = "{0}: JSON 필드·값·null")
    @MethodSource("serializationExamples")
    fun writesJson(name: String, sample: Any, expectedJson: String, empty: Any, expectedEmptyJson: String) {
        // given: 도메인 DTO와 명시적인 HTTP JSON 기대값
        val expected = mapper.readTree(expectedJson)
        val expectedEmpty = mapper.readTree(expectedEmptyJson)
        // when
        val actual = mapper.readTree(mapper.writeValueAsString(sample))
        val actualEmpty = mapper.readTree(mapper.writeValueAsString(empty))
        // then
        assertEquals(expected, actual, "$name JSON")
        assertEquals(expectedEmpty, actualEmpty, "$name null JSON")
    }

    @ParameterizedTest(name = "{0}: 요청 값·누락·명시적 null")
    @MethodSource("requestExamples")
    fun readsRequestJson(name: String, expected: Any, json: String, empty: Any, emptyJson: String) {
        // given: 값이 있는 입력, 필드가 누락된 입력, 명시적 null 입력
        val type = expected.javaClass
        // when
        val actual = mapper.readValue(json, type)
        val missing = mapper.readValue("{}", type)
        val explicitNull = mapper.readValue(emptyJson, type)
        // then
        assertEquals(expected, actual, "$name request values")
        assertEquals(empty, missing, "$name missing optional fields")
        assertEquals(empty, explicitNull, "$name explicit null fields")
    }

    companion object {
        private val requestCases = listOf(
            Arguments.of(
                "ClosetItemSelectRequest",
                ClosetItemSelectRequest(itemList = emptyList()),
                """{"itemList":[]}""",
                ClosetItemSelectRequest(null),
                """{"itemList":null}""",
            ),
            Arguments.of(
                "ClosetRequest",
                ClosetRequest(
                    name = "name-value",
                    coverImgUrl = "coverImgUrl-value",
                    closetStatus = ClosetStatus.PUBLIC,
                    colorScheme = ClosetColor.PURPLE,
                ),
                """
                {
                  "name": "name-value",
                  "coverImgUrl": "coverImgUrl-value",
                  "closetStatus": "PUBLIC",
                  "colorScheme": "PURPLE"
                }
                """.trimIndent(),
                ClosetRequest(null, null, null, null),
                """{"name":null,"coverImgUrl":null,"closetStatus":null,"colorScheme":null}""",
            ),
        )

        private val responseCases = listOf(
            Arguments.of(
                "ClosetDetailResponse",
                ClosetDetailResponse.of(
                    PageImpl(emptyList<String>(), PageRequest.of(0, 2), 3L),
                    Closet.builder().id(17L).name("name-value").coverImgUrl("coverImgUrl-value")
                        .closetStatus(ClosetStatus.PUBLIC).color(ClosetColor.PURPLE).build(),
                ),
                """
                {
                  "closetStatus": "PUBLIC",
                  "colorScheme": "PURPLE",
                  "content": [],
                  "coverImgUrl": "coverImgUrl-value",
                  "hasNext": true,
                  "id": 17,
                  "itemNum": 3,
                  "name": "name-value",
                  "page": 0
                }
                """.trimIndent(),
                ClosetDetailResponse<String>(),
                """
                {
                  "closetStatus": null,
                  "colorScheme": null,
                  "content": null,
                  "coverImgUrl": null,
                  "hasNext": null,
                  "id": null,
                  "itemNum": null,
                  "name": null,
                  "page": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "ClosetListCountResponse",
                ClosetListCountResponse(closetCount = 17L, closetList = emptyList()),
                """{"closetCount":17,"closetList":[]}""",
                ClosetListCountResponse(null, null),
                """{"closetCount":null,"closetList":null}""",
            ),
            Arguments.of(
                "ClosetNameCheckResponse",
                ClosetNameCheckResponse(isDuplicated = true),
                """{"isDuplicated":true}""",
                ClosetNameCheckResponse(null),
                """{"isDuplicated":null}""",
            ),
            Arguments.of(
                "ClosetResponse",
                ClosetResponse(
                    id = 17L,
                    name = "name-value",
                    coverImgUrl = "coverImgUrl-value",
                    closetStatus = ClosetStatus.PUBLIC,
                    colorScheme = ClosetColor.PURPLE,
                    itemNum = 17L,
                ),
                """
                {
                  "id": 17,
                  "name": "name-value",
                  "coverImgUrl": "coverImgUrl-value",
                  "closetStatus": "PUBLIC",
                  "colorScheme": "PURPLE",
                  "itemNum": 17
                }
                """.trimIndent(),
                ClosetResponse(null, null, null, null, null, null),
                """
                {
                  "id": null,
                  "name": null,
                  "coverImgUrl": null,
                  "closetStatus": null,
                  "colorScheme": null,
                  "itemNum": null
                }
                """.trimIndent(),
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases + responseCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
