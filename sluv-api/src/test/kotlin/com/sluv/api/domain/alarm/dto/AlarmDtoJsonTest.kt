package com.sluv.api.domain.alarm.dto

import com.sluv.api.alarm.dto.response.AlarmCheckResponse
import com.sluv.api.alarm.dto.response.AlarmResponse
import com.sluv.domain.alarm.enums.AlarmStatus
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class AlarmDtoJsonTest {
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

    companion object {
        private val responseCases = listOf(
            Arguments.of(
                "AlarmCheckResponse",
                AlarmCheckResponse(isAllRead = true),
                """{"isAllRead":true}""",
                AlarmCheckResponse(null),
                """{"isAllRead":null}""",
            ),
            Arguments.of(
                "AlarmResponse",
                AlarmResponse(
                    alarmId = 17L,
                    title = "title-value",
                    body = "body-value",
                    type = "type-value",
                    itemId = 17L,
                    questionId = 17L,
                    commentId = 17L,
                    followerId = 17L,
                    itemEditReqId = 17L,
                    images = emptyList(),
                    userImageUrl = "userImageUrl-value",
                    itemEditType = "itemEditType-value",
                    cratedAt = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    alarmStatus = AlarmStatus.ACTIVE,
                ),
                """
                {
                  "alarmId": 17,
                  "title": "title-value",
                  "body": "body-value",
                  "type": "type-value",
                  "itemId": 17,
                  "questionId": 17,
                  "commentId": 17,
                  "followerId": 17,
                  "itemEditReqId": 17,
                  "images": [],
                  "userImageUrl": "userImageUrl-value",
                  "itemEditType": "itemEditType-value",
                  "cratedAt": "2024-01-02T03:04:05",
                  "alarmStatus": "ACTIVE"
                }
                """.trimIndent(),
                AlarmResponse(
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                ),
                """
                {
                  "alarmId": null,
                  "title": null,
                  "body": null,
                  "type": null,
                  "itemId": null,
                  "questionId": null,
                  "commentId": null,
                  "followerId": null,
                  "itemEditReqId": null,
                  "images": null,
                  "userImageUrl": null,
                  "itemEditType": null,
                  "cratedAt": null,
                  "alarmStatus": null
                }
                """.trimIndent(),
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = responseCases
    }
}
