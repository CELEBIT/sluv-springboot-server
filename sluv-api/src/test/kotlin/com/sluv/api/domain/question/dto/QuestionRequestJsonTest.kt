package com.sluv.api.domain.question.dto

import com.sluv.api.question.dto.request.QuestionBuyPostReqDto
import com.sluv.api.question.dto.request.QuestionFindPostReqDto
import com.sluv.api.question.dto.request.QuestionHowaboutPostReqDto
import com.sluv.api.question.dto.request.QuestionImgReqDto
import com.sluv.api.question.dto.request.QuestionItemReqDto
import com.sluv.api.question.dto.request.QuestionRecommendPostReqDto
import com.sluv.api.question.dto.request.QuestionReportReqDto
import com.sluv.api.question.dto.request.QuestionVoteReqDto
import com.sluv.domain.question.enums.QuestionReportReason
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class QuestionRequestJsonTest {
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
                "QuestionBuyPostReqDto",
                QuestionBuyPostReqDto(
                    id = 17L,
                    title = "title-value",
                    imgList = emptyList(),
                    itemList = emptyList(),
                    voteEndTime = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                ),
                """
                {
                  "id": 17,
                  "title": "title-value",
                  "imgList": [],
                  "itemList": [],
                  "voteEndTime": "2024-01-02T03:04:05"
                }
                """.trimIndent(),
                QuestionBuyPostReqDto(null, null, null, null, null),
                """{"id":null,"title":null,"imgList":null,"itemList":null,"voteEndTime":null}""",
            ),
            Arguments.of(
                "QuestionFindPostReqDto",
                QuestionFindPostReqDto(
                    id = 17L,
                    celebId = 17L,
                    newCelebId = 17L,
                    title = "title-value",
                    content = "content-value",
                    imgList = emptyList(),
                    itemList = emptyList(),
                ),
                """
                {
                  "id": 17,
                  "celebId": 17,
                  "newCelebId": 17,
                  "title": "title-value",
                  "content": "content-value",
                  "imgList": [],
                  "itemList": []
                }
                """.trimIndent(),
                QuestionFindPostReqDto(null, null, null, null, null, null, null),
                """
                {
                  "id": null,
                  "celebId": null,
                  "newCelebId": null,
                  "title": null,
                  "content": null,
                  "imgList": null,
                  "itemList": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionHowaboutPostReqDto",
                QuestionHowaboutPostReqDto(
                    id = 17L,
                    title = "title-value",
                    content = "content-value",
                    imgList = emptyList(),
                    itemList = emptyList(),
                ),
                """{"id":17,"title":"title-value","content":"content-value","imgList":[],"itemList":[]}""",
                QuestionHowaboutPostReqDto(null, null, null, null, null),
                """{"id":null,"title":null,"content":null,"imgList":null,"itemList":null}""",
            ),
            Arguments.of(
                "QuestionImgReqDto",
                QuestionImgReqDto(
                    imgUrl = "imgUrl-value",
                    description = "description-value",
                    representFlag = true,
                    sortOrder = 17,
                ),
                """
                {
                  "imgUrl": "imgUrl-value",
                  "description": "description-value",
                  "representFlag": true,
                  "sortOrder": 17
                }
                """.trimIndent(),
                QuestionImgReqDto(null, null, null, null),
                """{"imgUrl":null,"description":null,"representFlag":null,"sortOrder":null}""",
            ),
            Arguments.of(
                "QuestionItemReqDto",
                QuestionItemReqDto(
                    itemId = 17L,
                    description = "description-value",
                    representFlag = true,
                    sortOrder = 17,
                ),
                """{"itemId":17,"description":"description-value","representFlag":true,"sortOrder":17}""",
                QuestionItemReqDto(null, null, null, null),
                """{"itemId":null,"description":null,"representFlag":null,"sortOrder":null}""",
            ),
            Arguments.of(
                "QuestionRecommendPostReqDto",
                QuestionRecommendPostReqDto(
                    id = 17L,
                    title = "title-value",
                    categoryNameList = emptyList(),
                    content = "content-value",
                    imgList = emptyList(),
                    itemList = emptyList(),
                ),
                """
                {
                  "id": 17,
                  "title": "title-value",
                  "categoryNameList": [],
                  "content": "content-value",
                  "imgList": [],
                  "itemList": []
                }
                """.trimIndent(),
                QuestionRecommendPostReqDto(null, null, null, null, null, null),
                """
                {
                  "id": null,
                  "title": null,
                  "categoryNameList": null,
                  "content": null,
                  "imgList": null,
                  "itemList": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionReportReqDto",
                QuestionReportReqDto(reason = QuestionReportReason.SPAM_OR_AD, content = "content-value"),
                """{"reason":"SPAM_OR_AD","content":"content-value"}""",
                QuestionReportReqDto(null, null),
                """{"reason":null,"content":null}""",
            ),
            Arguments.of(
                "QuestionVoteReqDto",
                QuestionVoteReqDto(voteSortOrder = 17L),
                """{"voteSortOrder":17}""",
                QuestionVoteReqDto(null),
                """{"voteSortOrder":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
