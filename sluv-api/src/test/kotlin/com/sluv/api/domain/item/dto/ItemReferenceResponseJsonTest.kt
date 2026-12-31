package com.sluv.api.domain.item.dto

import com.sluv.api.item.dto.response.HashtagPostResponseDto
import com.sluv.api.item.dto.response.HashtagResponseDto
import com.sluv.api.item.dto.response.HotPlaceResDto
import com.sluv.api.item.dto.response.ItemCategoryChildResponseDto
import com.sluv.api.item.dto.response.ItemCategoryDto
import com.sluv.api.item.dto.response.ItemCategoryParentResponseDto
import com.sluv.api.item.dto.response.ItemDetailFixData
import com.sluv.api.item.dto.response.ItemDetailResDto
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class ItemReferenceResponseJsonTest {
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
                "HashtagPostResponseDto",
                HashtagPostResponseDto(hashtagId = 17L, hashtagContent = "hashtagContent-value"),
                """{"hashtagId":17,"hashtagContent":"hashtagContent-value"}""",
                HashtagPostResponseDto(null, null),
                """{"hashtagId":null,"hashtagContent":null}""",
            ),
            Arguments.of(
                "HashtagResponseDto",
                HashtagResponseDto(hashtagId = 17L, hashtagContent = "hashtagContent-value", count = 17L),
                """{"hashtagId":17,"hashtagContent":"hashtagContent-value","count":17}""",
                HashtagResponseDto(null, null, null),
                """{"hashtagId":null,"hashtagContent":null,"count":null}""",
            ),
            Arguments.of(
                "HotPlaceResDto",
                HotPlaceResDto(placeName = "placeName-value"),
                """{"placeName":"placeName-value"}""",
                HotPlaceResDto(null),
                """{"placeName":null}""",
            ),
            Arguments.of(
                "ItemCategoryChildResponseDto",
                ItemCategoryChildResponseDto(id = 17L, name = "name-value"),
                """{"id":17,"name":"name-value"}""",
                ItemCategoryChildResponseDto(null, null),
                """{"id":null,"name":null}""",
            ),
            Arguments.of(
                "ItemCategoryDto",
                ItemCategoryDto(id = 17L, parentId = 17L, name = "name-value", parentName = "parentName-value"),
                """{"id":17,"parentId":17,"name":"name-value","parentName":"parentName-value"}""",
                ItemCategoryDto(null, null, null, null),
                """{"id":null,"parentId":null,"name":null,"parentName":null}""",
            ),
            Arguments.of(
                "ItemCategoryParentResponseDto",
                ItemCategoryParentResponseDto(id = 17L, name = "name-value", subCategoryList = emptyList()),
                """{"id":17,"name":"name-value","subCategoryList":[]}""",
                ItemCategoryParentResponseDto(null, null, null),
                """{"id":null,"name":null,"subCategoryList":null}""",
            ),
            Arguments.of(
                "ItemDetailFixData",
                ItemDetailFixData(
                    imgList = emptyList(),
                    celeb = null,
                    newCeleb = null,
                    category = null,
                    itemName = "itemName-value",
                    brand = null,
                    newBrand = null,
                    linkList = emptyList(),
                    writer = null,
                    whenDiscovery = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    whereDiscovery = "whereDiscovery-value",
                    price = 17,
                    additionalInfo = "additionalInfo-value",
                    hashTagList = emptyList(),
                    infoSource = "infoSource-value",
                    color = "color-value",
                ),
                """
                {
                  "imgList": [],
                  "celeb": null,
                  "newCeleb": null,
                  "category": null,
                  "itemName": "itemName-value",
                  "brand": null,
                  "newBrand": null,
                  "linkList": [],
                  "writer": null,
                  "whenDiscovery": "2024-01-02T03:04:05",
                  "whereDiscovery": "whereDiscovery-value",
                  "price": 17,
                  "additionalInfo": "additionalInfo-value",
                  "hashTagList": [],
                  "infoSource": "infoSource-value",
                  "color": "color-value"
                }
                """.trimIndent(),
                ItemDetailFixData(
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
                  "imgList": null,
                  "celeb": null,
                  "newCeleb": null,
                  "category": null,
                  "itemName": null,
                  "brand": null,
                  "newBrand": null,
                  "linkList": null,
                  "writer": null,
                  "whenDiscovery": null,
                  "whereDiscovery": null,
                  "price": null,
                  "additionalInfo": null,
                  "hashTagList": null,
                  "infoSource": null,
                  "color": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "ItemDetailResDto",
                ItemDetailResDto(
                    imgList = emptyList(),
                    celeb = null,
                    newCeleb = null,
                    category = null,
                    itemName = "itemName-value",
                    brand = null,
                    newBrand = null,
                    likeNum = 17,
                    likeStatus = true,
                    scrapNum = 17,
                    scrapStatus = true,
                    viewNum = 17L,
                    linkList = emptyList(),
                    writer = null,
                    whenDiscovery = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    whereDiscovery = "whereDiscovery-value",
                    price = 17,
                    additionalInfo = "additionalInfo-value",
                    hashTagList = emptyList(),
                    infoSource = "infoSource-value",
                    color = "color-value",
                    followStatus = true,
                    hasMine = true,
                ),
                """
                {
                  "imgList": [],
                  "celeb": null,
                  "newCeleb": null,
                  "category": null,
                  "itemName": "itemName-value",
                  "brand": null,
                  "newBrand": null,
                  "likeNum": 17,
                  "likeStatus": true,
                  "scrapNum": 17,
                  "scrapStatus": true,
                  "viewNum": 17,
                  "linkList": [],
                  "writer": null,
                  "whenDiscovery": "2024-01-02T03:04:05",
                  "whereDiscovery": "whereDiscovery-value",
                  "price": 17,
                  "additionalInfo": "additionalInfo-value",
                  "hashTagList": [],
                  "infoSource": "infoSource-value",
                  "color": "color-value",
                  "followStatus": true,
                  "hasMine": true
                }
                """.trimIndent(),
                ItemDetailResDto(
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
                  "imgList": null,
                  "celeb": null,
                  "newCeleb": null,
                  "category": null,
                  "itemName": null,
                  "brand": null,
                  "newBrand": null,
                  "likeNum": null,
                  "likeStatus": null,
                  "scrapNum": null,
                  "scrapStatus": null,
                  "viewNum": null,
                  "linkList": null,
                  "writer": null,
                  "whenDiscovery": null,
                  "whereDiscovery": null,
                  "price": null,
                  "additionalInfo": null,
                  "hashTagList": null,
                  "infoSource": null,
                  "color": null,
                  "followStatus": null,
                  "hasMine": null
                }
                """.trimIndent(),
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = responseCases
    }
}
