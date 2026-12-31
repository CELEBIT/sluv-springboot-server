package com.sluv.api.domain.comment.dto

import com.sluv.api.comment.dto.request.CommentItemRequest
import com.sluv.api.comment.dto.request.CommentPostRequest
import com.sluv.api.comment.dto.request.CommentReportPostRequest
import com.sluv.api.comment.dto.response.CommentItemResponse
import com.sluv.api.comment.dto.response.CommentResponse
import com.sluv.api.comment.dto.response.CommentSimpleResponse
import com.sluv.api.comment.dto.response.SubCommentPageResponse
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.enums.CommentReportReason
import com.sluv.domain.comment.enums.CommentStatus
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class CommentDtoJsonTest {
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
                "CommentItemRequest",
                CommentItemRequest(itemId = 17L, sortOrder = 17),
                """{"itemId":17,"sortOrder":17}""",
                CommentItemRequest(null, null),
                """{"itemId":null,"sortOrder":null}""",
            ),
            Arguments.of(
                "CommentPostRequest",
                CommentPostRequest(content = "content-value", imgList = emptyList(), itemList = emptyList()),
                """{"content":"content-value","imgList":[],"itemList":[]}""",
                CommentPostRequest(null, null, null),
                """{"content":null,"imgList":null,"itemList":null}""",
            ),
            Arguments.of(
                "CommentReportPostRequest",
                CommentReportPostRequest(reason = CommentReportReason.SPAM_OR_AD, content = "content-value"),
                """{"reason":"SPAM_OR_AD","content":"content-value"}""",
                CommentReportPostRequest(null, null),
                """{"reason":null,"content":null}""",
            ),
        )

        private val responseCases = listOf(
            Arguments.of(
                "CommentItemResponse",
                CommentItemResponse(item = null, sortOrder = 17),
                """{"item":null,"sortOrder":17}""",
                CommentItemResponse(null, null),
                """{"item":null,"sortOrder":null}""",
            ),
            Arguments.of(
                "CommentResponse",
                CommentResponse(
                    id = 17L,
                    user = null,
                    content = "content-value",
                    imgUrlList = emptyList(),
                    itemList = emptyList(),
                    createdAt = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    likeNum = 17,
                    likeStatus = true,
                    hasMine = true,
                    modifyStatus = true,
                    commentStatus = CommentStatus.ACTIVE,
                ),
                """
                {
                  "id": 17,
                  "user": null,
                  "content": "content-value",
                  "imgUrlList": [],
                  "itemList": [],
                  "createdAt": "2024-01-02T03:04:05",
                  "likeNum": 17,
                  "likeStatus": true,
                  "hasMine": true,
                  "modifyStatus": true,
                  "commentStatus": "ACTIVE"
                }
                """.trimIndent(),
                CommentResponse(null, null, null, null, null, null, null, null, null, null, null),
                """
                {
                  "id": null,
                  "user": null,
                  "content": null,
                  "imgUrlList": null,
                  "itemList": null,
                  "createdAt": null,
                  "likeNum": null,
                  "likeStatus": null,
                  "hasMine": null,
                  "modifyStatus": null,
                  "commentStatus": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "CommentSimpleResponse",
                CommentSimpleResponse(
                    id = 17L,
                    questionId = 17L,
                    questionTitle = "questionTitle-value",
                    content = "content-value",
                    commentStatus = CommentStatus.ACTIVE,
                ),
                """
                {
                  "id": 17,
                  "questionId": 17,
                  "questionTitle": "questionTitle-value",
                  "content": "content-value",
                  "commentStatus": "ACTIVE"
                }
                """.trimIndent(),
                CommentSimpleResponse(null, null, null, null, null),
                """{"id":null,"questionId":null,"questionTitle":null,"content":null,"commentStatus":null}""",
            ),
            Arguments.of(
                "SubCommentPageResponse",
                SubCommentPageResponse.of(
                    PageImpl(emptyList<Comment>(), PageRequest.of(1, 1), 4L),
                    emptyList(),
                    2L,
                ),
                """{"content":[],"hasNext":true,"page":1,"restCommentNum":2}""",
                SubCommentPageResponse<Any>(),
                """{"content":null,"hasNext":null,"page":null,"restCommentNum":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases + responseCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
