package com.sluv.api.domain.celeb.dto

import com.sluv.api.celeb.dto.request.InterestedCelebPostRequest
import com.sluv.api.celeb.dto.request.NewCelebPostRequest
import com.sluv.api.celeb.dto.request.RecentSelectCelebRequest
import com.sluv.api.celeb.dto.response.CelebActivityResponse
import com.sluv.api.celeb.dto.response.CelebChipResponse
import com.sluv.api.celeb.dto.response.CelebSearchByCategoryResponse
import com.sluv.api.celeb.dto.response.CelebSearchResponse
import com.sluv.api.celeb.dto.response.InterestedCelebCategoryResponse
import com.sluv.api.celeb.dto.response.InterestedCelebChildResponse
import com.sluv.api.celeb.dto.response.InterestedCelebParentResponse
import com.sluv.api.celeb.dto.response.InterestedCelebResponse
import com.sluv.api.celeb.dto.response.NewCelebPostResponse
import com.sluv.api.celeb.dto.response.RecentSelectCelebResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class CelebDtoJsonTest {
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
                "InterestedCelebPostRequest",
                InterestedCelebPostRequest(celebIdList = emptyList(), celebNameList = emptyList()),
                """{"celebIdList":[],"celebNameList":[]}""",
                InterestedCelebPostRequest(null, null),
                """{"celebIdList":null,"celebNameList":null}""",
            ),
            Arguments.of(
                "NewCelebPostRequest",
                NewCelebPostRequest(newCelebName = "newCelebName-value"),
                """{"newCelebName":"newCelebName-value"}""",
                NewCelebPostRequest(null),
                """{"newCelebName":null}""",
            ),
            Arguments.of(
                "RecentSelectCelebRequest",
                RecentSelectCelebRequest(celebId = 17L, newCelebId = 17L),
                """{"celebId":17,"newCelebId":17}""",
                RecentSelectCelebRequest(null, null),
                """{"celebId":null,"newCelebId":null}""",
            ),
        )

        private val responseCases = listOf(
            Arguments.of(
                "CelebActivityResponse",
                CelebActivityResponse(activityName = "activityName-value"),
                """{"activityName":"activityName-value"}""",
                CelebActivityResponse(null),
                """{"activityName":null}""",
            ),
            Arguments.of(
                "CelebChipResponse",
                CelebChipResponse(celebId = 17L, celebName = "celebName-value"),
                """{"celebId":17,"celebName":"celebName-value"}""",
                CelebChipResponse(null, null),
                """{"celebId":null,"celebName":null}""",
            ),
            Arguments.of(
                "CelebSearchByCategoryResponse",
                CelebSearchByCategoryResponse(
                    categoryId = 17L,
                    categoryName = "categoryName-value",
                    celebList = emptyList(),
                ),
                """{"categoryId":17,"categoryName":"categoryName-value","celebList":[]}""",
                CelebSearchByCategoryResponse(null, null, null),
                """{"categoryId":null,"categoryName":null,"celebList":null}""",
            ),
            Arguments.of(
                "CelebSearchResponse",
                CelebSearchResponse(
                    id = 17L,
                    parentId = 17L,
                    category = "category-value",
                    celebParentNameKr = "celebParentNameKr-value",
                    celebChildNameKr = "celebChildNameKr-value",
                    celebTotalNameKr = "celebTotalNameKr-value",
                    celebTotalNameEn = "celebTotalNameEn-value",
                ),
                """
                {
                  "id": 17,
                  "parentId": 17,
                  "category": "category-value",
                  "celebParentNameKr": "celebParentNameKr-value",
                  "celebChildNameKr": "celebChildNameKr-value",
                  "celebTotalNameKr": "celebTotalNameKr-value",
                  "celebTotalNameEn": "celebTotalNameEn-value"
                }
                """.trimIndent(),
                CelebSearchResponse(null, null, null, null, null, null, null),
                """
                {
                  "id": null,
                  "parentId": null,
                  "category": null,
                  "celebParentNameKr": null,
                  "celebChildNameKr": null,
                  "celebTotalNameKr": null,
                  "celebTotalNameEn": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "InterestedCelebCategoryResponse",
                InterestedCelebCategoryResponse(categoryName = "categoryName-value", celebList = emptyList()),
                """{"categoryName":"categoryName-value","celebList":[]}""",
                InterestedCelebCategoryResponse(null, null),
                """{"categoryName":null,"celebList":null}""",
            ),
            Arguments.of(
                "InterestedCelebChildResponse",
                InterestedCelebChildResponse(
                    id = 17L,
                    celebNameKr = "celebNameKr-value",
                    celebCategory = "celebCategory-value",
                ),
                """{"id":17,"celebNameKr":"celebNameKr-value","celebCategory":"celebCategory-value"}""",
                InterestedCelebChildResponse(null, null, null),
                """{"id":null,"celebNameKr":null,"celebCategory":null}""",
            ),
            Arguments.of(
                "InterestedCelebParentResponse",
                InterestedCelebParentResponse(
                    id = 17L,
                    celebNameKr = "celebNameKr-value",
                    celebCategory = "celebCategory-value",
                    isNewCeleb = true,
                    subCelebList = emptyList(),
                ),
                """
                {
                  "id": 17,
                  "celebNameKr": "celebNameKr-value",
                  "celebCategory": "celebCategory-value",
                  "isNewCeleb": true,
                  "subCelebList": []
                }
                """.trimIndent(),
                InterestedCelebParentResponse(null, null, null, null, null),
                """{"id":null,"celebNameKr":null,"celebCategory":null,"isNewCeleb":null,"subCelebList":null}""",
            ),
            Arguments.of(
                "InterestedCelebResponse",
                InterestedCelebResponse(
                    id = 17L,
                    celebNameKr = "celebNameKr-value",
                    celebCategory = "celebCategory-value",
                ),
                """{"id":17,"celebNameKr":"celebNameKr-value","celebCategory":"celebCategory-value"}""",
                InterestedCelebResponse(null, null, null),
                """{"id":null,"celebNameKr":null,"celebCategory":null}""",
            ),
            Arguments.of(
                "NewCelebPostResponse",
                NewCelebPostResponse(newCelebId = 17L, newCelebName = "newCelebName-value"),
                """{"newCelebId":17,"newCelebName":"newCelebName-value"}""",
                NewCelebPostResponse(null, null),
                """{"newCelebId":null,"newCelebName":null}""",
            ),
            Arguments.of(
                "RecentSelectCelebResponse",
                RecentSelectCelebResponse(
                    id = 17L,
                    parentId = 17L,
                    childCelebName = "childCelebName-value",
                    parentCelebName = "parentCelebName-value",
                    flag = "flag-value",
                ),
                """
                {
                  "id": 17,
                  "parentId": 17,
                  "childCelebName": "childCelebName-value",
                  "parentCelebName": "parentCelebName-value",
                  "flag": "flag-value"
                }
                """.trimIndent(),
                RecentSelectCelebResponse(null, null, null, null, null),
                """{"id":null,"parentId":null,"childCelebName":null,"parentCelebName":null,"flag":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = requestCases + responseCases

        @JvmStatic
        fun requestExamples(): List<Arguments> = requestCases
    }
}
