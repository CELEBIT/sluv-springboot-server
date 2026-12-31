package com.sluv.api.domain.search.dto

import com.sluv.api.search.dto.response.RecentSearchChipResDto
import com.sluv.api.search.dto.response.SearchItemCountResDto
import com.sluv.api.search.dto.response.SearchKeywordResDto
import com.sluv.api.search.dto.response.SearchKeywordTotalResDto
import com.sluv.api.search.dto.response.SearchTotalResDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class SearchDtoJsonTest {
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
                "RecentSearchChipResDto",
                RecentSearchChipResDto(keyword = "keyword-value"),
                """{"keyword":"keyword-value"}""",
                RecentSearchChipResDto(null),
                """{"keyword":null}""",
            ),
            Arguments.of(
                "SearchItemCountResDto",
                SearchItemCountResDto(itemCount = 17L),
                """{"itemCount":17}""",
                SearchItemCountResDto(null),
                """{"itemCount":null}""",
            ),
            Arguments.of(
                "SearchKeywordResDto",
                SearchKeywordResDto(keyword = "keyword-value"),
                """{"keyword":"keyword-value"}""",
                SearchKeywordResDto(null),
                """{"keyword":null}""",
            ),
            Arguments.of(
                "SearchKeywordTotalResDto",
                SearchKeywordTotalResDto(
                    celebList = emptyList(),
                    brandList = emptyList(),
                    itemList = emptyList(),
                ),
                """{"celebList":[],"brandList":[],"itemList":[]}""",
                SearchKeywordTotalResDto(null, null, null),
                """{"celebList":null,"brandList":null,"itemList":null}""",
            ),
            Arguments.of(
                "SearchTotalResDto",
                SearchTotalResDto(itemList = emptyList(), questionList = emptyList(), userList = emptyList()),
                """{"itemList":[],"questionList":[],"userList":[]}""",
                SearchTotalResDto(null, null, null),
                """{"itemList":null,"questionList":null,"userList":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = responseCases
    }
}
