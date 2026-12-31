package com.sluv.api.domain.item.dto

import com.sluv.api.item.dto.response.ItemEditReqResponseDto
import com.sluv.api.item.dto.response.ItemHashtagResponseDto
import com.sluv.api.item.dto.response.ItemKeywordSearchResDto
import com.sluv.api.item.dto.response.ItemPostResDto
import com.sluv.api.item.dto.response.PlaceRankResDto
import com.sluv.api.item.dto.response.TempItemCountResDto
import com.sluv.api.item.dto.response.TempItemPostResDto
import com.sluv.api.item.dto.response.TempItemResDto
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class ItemResponseJsonTest {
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
                "ItemEditReqResponseDto",
                ItemEditReqResponseDto(itemSimpleDto = null, content = "content-value"),
                """{"itemSimpleDto":null,"content":"content-value"}""",
                ItemEditReqResponseDto(null, null),
                """{"itemSimpleDto":null,"content":null}""",
            ),
            Arguments.of(
                "ItemHashtagResponseDto",
                ItemHashtagResponseDto(hashtagId = 17L, hashtagContent = "hashtagContent-value"),
                """{"hashtagId":17,"hashtagContent":"hashtagContent-value"}""",
                ItemHashtagResponseDto(null, null),
                """{"hashtagId":null,"hashtagContent":null}""",
            ),
            Arguments.of(
                "ItemKeywordSearchResDto",
                ItemKeywordSearchResDto(
                    itemId = 17L,
                    brandName = "brandName-value",
                    itemName = "itemName-value",
                    parentCategoryName = "parentCategoryName-value",
                    childCategoryName = "childCategoryName-value",
                ),
                """
                {
                  "itemId": 17,
                  "brandName": "brandName-value",
                  "itemName": "itemName-value",
                  "parentCategoryName": "parentCategoryName-value",
                  "childCategoryName": "childCategoryName-value"
                }
                """.trimIndent(),
                ItemKeywordSearchResDto(null, null, null, null, null),
                """
                {
                  "itemId": null,
                  "brandName": null,
                  "itemName": null,
                  "parentCategoryName": null,
                  "childCategoryName": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "ItemPostResDto",
                ItemPostResDto(itemId = 17L),
                """{"itemId":17}""",
                ItemPostResDto(null),
                """{"itemId":null}""",
            ),
            Arguments.of(
                "PlaceRankResDto",
                PlaceRankResDto(placeName = "placeName-value"),
                """{"placeName":"placeName-value"}""",
                PlaceRankResDto(null),
                """{"placeName":null}""",
            ),
            Arguments.of(
                "TempItemCountResDto",
                TempItemCountResDto(tempItemCount = 17L),
                """{"tempItemCount":17}""",
                TempItemCountResDto(null),
                """{"tempItemCount":null}""",
            ),
            Arguments.of(
                "TempItemPostResDto",
                TempItemPostResDto(tempItemId = 17L),
                """{"tempItemId":17}""",
                TempItemPostResDto(null),
                """{"tempItemId":null}""",
            ),
            Arguments.of(
                "TempItemResDto",
                TempItemResDto(
                    id = 17L,
                    imgList = emptyList(),
                    celeb = null,
                    whenDiscovery = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    whereDiscovery = "whereDiscovery-value",
                    category = null,
                    brand = null,
                    itemName = "itemName-value",
                    price = 17,
                    additionalInfo = "additionalInfo-value",
                    hashTagList = emptyList(),
                    linkList = emptyList(),
                    infoSource = "infoSource-value",
                    newCeleb = null,
                    newBrand = null,
                    updatedAt = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                ),
                """
                {
                  "id": 17,
                  "imgList": [],
                  "celeb": null,
                  "whenDiscovery": "2024-01-02T03:04:05",
                  "whereDiscovery": "whereDiscovery-value",
                  "category": null,
                  "brand": null,
                  "itemName": "itemName-value",
                  "price": 17,
                  "additionalInfo": "additionalInfo-value",
                  "hashTagList": [],
                  "linkList": [],
                  "infoSource": "infoSource-value",
                  "newCeleb": null,
                  "newBrand": null,
                  "updatedAt": "2024-01-02T03:04:05"
                }
                """.trimIndent(),
                TempItemResDto(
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
                  "celeb": null,
                  "whenDiscovery": null,
                  "whereDiscovery": null,
                  "category": null,
                  "brand": null,
                  "itemName": null,
                  "price": null,
                  "additionalInfo": null,
                  "hashTagList": null,
                  "linkList": null,
                  "infoSource": null,
                  "newCeleb": null,
                  "newBrand": null,
                  "updatedAt": null
                }
                """.trimIndent(),
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = responseCases
    }
}
