package com.sluv.api.domain.item.dto

import com.sluv.api.item.dto.request.HashtagRequestDto
import com.sluv.api.item.dto.request.ItemEditReqDto
import com.sluv.api.item.dto.request.ItemPostReqDto
import com.sluv.api.item.dto.request.ItemReportReqDto
import com.sluv.api.item.dto.request.PlaceRankReqDto
import com.sluv.api.item.dto.request.TempItemPostReqDto
import com.sluv.domain.item.enums.ItemEditReqReason
import com.sluv.domain.item.enums.ItemReportReason
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class ItemRequestJsonTest {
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
                "HashtagRequestDto",
                HashtagRequestDto(hashtagContent = "hashtagContent-value"),
                """{"hashtagContent":"hashtagContent-value"}""",
                HashtagRequestDto(null),
                """{"hashtagContent":null}""",
            ),
            Arguments.of(
                "ItemEditReqDto",
                ItemEditReqDto(reason = ItemEditReqReason.WRONG_CELEB, content = "content-value"),
                """{"reason":"WRONG_CELEB","content":"content-value"}""",
                ItemEditReqDto(null, null),
                """{"reason":null,"content":null}""",
            ),
            Arguments.of(
                "ItemPostReqDto",
                ItemPostReqDto(
                    id = 17L,
                    imgList = emptyList(),
                    celebId = 17L,
                    whenDiscovery = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    whereDiscovery = "whereDiscovery-value",
                    categoryId = 17L,
                    brandId = 17L,
                    itemName = "itemName-value",
                    price = 17,
                    color = "color-value",
                    additionalInfo = "additionalInfo-value",
                    hashTagIdList = emptyList(),
                    linkList = emptyList(),
                    infoSource = "infoSource-value",
                    newCelebId = 17L,
                    newBrandId = 17L,
                ),
                """
                {
                  "additionalInfo": "additionalInfo-value",
                  "brandId": 17,
                  "categoryId": 17,
                  "celebId": 17,
                  "color": "color-value",
                  "hashTagIdList": [],
                  "id": 17,
                  "imgList": [],
                  "infoSource": "infoSource-value",
                  "itemName": "itemName-value",
                  "linkList": [],
                  "newBrandId": 17,
                  "newCelebId": 17,
                  "price": 17,
                  "whenDiscovery": "2024-01-02T03:04:05",
                  "whereDiscovery": "whereDiscovery-value"
                }
                """.trimIndent(),
                ItemPostReqDto(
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
                    null,
                    null,
                ),
                """
                {
                  "additionalInfo": null,
                  "brandId": null,
                  "categoryId": null,
                  "celebId": null,
                  "color": null,
                  "hashTagIdList": null,
                  "id": null,
                  "imgList": null,
                  "infoSource": null,
                  "itemName": null,
                  "linkList": null,
                  "newBrandId": null,
                  "newCelebId": null,
                  "price": null,
                  "whenDiscovery": null,
                  "whereDiscovery": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "ItemReportReqDto",
                ItemReportReqDto(reason = ItemReportReason.SPAM_OR_AD, content = "content-value"),
                """{"reason":"SPAM_OR_AD","content":"content-value"}""",
                ItemReportReqDto(null, null),
                """{"reason":null,"content":null}""",
            ),
            Arguments.of(
                "PlaceRankReqDto",
                PlaceRankReqDto(placeName = "placeName-value"),
                """{"placeName":"placeName-value"}""",
                PlaceRankReqDto(null),
                """{"placeName":null}""",
            ),
            Arguments.of(
                "TempItemPostReqDto",
                TempItemPostReqDto(
                    id = 17L,
                    imgList = emptyList(),
                    celebId = 17L,
                    whenDiscovery = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    whereDiscovery = "whereDiscovery-value",
                    categoryId = 17L,
                    brandId = 17L,
                    itemName = "itemName-value",
                    price = 17,
                    color = "color-value",
                    additionalInfo = "additionalInfo-value",
                    hashTagIdList = emptyList(),
                    linkList = emptyList(),
                    infoSource = "infoSource-value",
                    newCelebId = 17L,
                    newBrandId = 17L,
                ),
                """
                {
                  "id": 17,
                  "imgList": [],
                  "celebId": 17,
                  "whenDiscovery": "2024-01-02T03:04:05",
                  "whereDiscovery": "whereDiscovery-value",
                  "categoryId": 17,
                  "brandId": 17,
                  "itemName": "itemName-value",
                  "price": 17,
                  "color": "color-value",
                  "additionalInfo": "additionalInfo-value",
                  "hashTagIdList": [],
                  "linkList": [],
                  "infoSource": "infoSource-value",
                  "newCelebId": 17,
                  "newBrandId": 17
                }
                """.trimIndent(),
                TempItemPostReqDto(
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
                    null,
                    null,
                ),
                """
                {
                  "id": null,
                  "imgList": null,
                  "celebId": null,
                  "whenDiscovery": null,
                  "whereDiscovery": null,
                  "categoryId": null,
                  "brandId": null,
                  "itemName": null,
                  "price": null,
                  "color": null,
                  "additionalInfo": null,
                  "hashTagIdList": null,
                  "linkList": null,
                  "infoSource": null,
                  "newCelebId": null,
                  "newBrandId": null
                }
                """.trimIndent(),
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
