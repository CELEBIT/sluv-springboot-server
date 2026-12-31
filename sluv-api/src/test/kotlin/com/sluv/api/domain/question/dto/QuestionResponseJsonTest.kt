package com.sluv.api.domain.question.dto

import com.sluv.api.question.dto.response.QuestionBuySimpleResDto
import com.sluv.api.question.dto.response.QuestionDetailTypeData
import com.sluv.api.question.dto.response.QuestionGetDetailResDto
import com.sluv.api.question.dto.response.QuestionHomeResDto
import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.api.question.dto.response.QuestionPostResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

class QuestionResponseJsonTest {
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
                "QuestionBuySimpleResDto",
                QuestionBuySimpleResDto(
                    qType = "qType-value",
                    id = 17L,
                    title = "title-value",
                    content = "content-value",
                    user = null,
                    voteNum = 17L,
                    imgList = emptyList(),
                    itemImgList = emptyList(),
                    voteEndTime = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    voteStatus = true,
                    selectedVoteNum = 17L,
                    hasMine = true,
                ),
                """
                {
                  "qType": "qType-value",
                  "id": 17,
                  "title": "title-value",
                  "content": "content-value",
                  "user": null,
                  "voteNum": 17,
                  "imgList": [],
                  "itemImgList": [],
                  "voteEndTime": "2024-01-02T03:04:05",
                  "voteStatus": true,
                  "selectedVoteNum": 17,
                  "hasMine": true
                }
                """.trimIndent(),
                QuestionBuySimpleResDto(null, null, null, null, null, null, null, null, null, null, null, null),
                """
                {
                  "qType": null,
                  "id": null,
                  "title": null,
                  "content": null,
                  "user": null,
                  "voteNum": null,
                  "imgList": null,
                  "itemImgList": null,
                  "voteEndTime": null,
                  "voteStatus": null,
                  "selectedVoteNum": null,
                  "hasMine": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionDetailTypeData",
                QuestionDetailTypeData(
                    celeb = null,
                    newCeleb = null,
                    voteEndTime = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    totalVoteNum = 17L,
                    voteStatus = 17L,
                    recommendCategories = emptyList(),
                ),
                """
                {
                  "celeb": null,
                  "newCeleb": null,
                  "voteEndTime": "2024-01-02T03:04:05",
                  "totalVoteNum": 17,
                  "voteStatus": 17,
                  "recommendCategories": []
                }
                """.trimIndent(),
                QuestionDetailTypeData(null, null, null, null, null, null),
                """
                {
                  "celeb": null,
                  "newCeleb": null,
                  "voteEndTime": null,
                  "totalVoteNum": null,
                  "voteStatus": null,
                  "recommendCategories": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionGetDetailResDto",
                QuestionGetDetailResDto(
                    qType = "qType-value",
                    user = null,
                    title = "title-value",
                    content = "content-value",
                    imgList = emptyList(),
                    itemList = emptyList(),
                    searchNum = 17L,
                    likeNum = 17L,
                    commentNum = 17L,
                    createdAt = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    hasLike = true,
                    hasMine = true,
                    voteEndTime = LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                    totalVoteNum = 17L,
                    voteStatus = 17L,
                    celeb = null,
                    newCeleb = null,
                    recommendCategoryList = emptyList(),
                ),
                """
                {
                  "qType": "qType-value",
                  "user": null,
                  "title": "title-value",
                  "content": "content-value",
                  "imgList": [],
                  "itemList": [],
                  "searchNum": 17,
                  "likeNum": 17,
                  "commentNum": 17,
                  "createdAt": "2024-01-02T03:04:05",
                  "hasLike": true,
                  "hasMine": true,
                  "voteEndTime": "2024-01-02T03:04:05",
                  "totalVoteNum": 17,
                  "voteStatus": 17,
                  "celeb": null,
                  "newCeleb": null,
                  "recommendCategoryList": []
                }
                """.trimIndent(),
                QuestionGetDetailResDto(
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
                  "qType": null,
                  "user": null,
                  "title": null,
                  "content": null,
                  "imgList": null,
                  "itemList": null,
                  "searchNum": null,
                  "likeNum": null,
                  "commentNum": null,
                  "createdAt": null,
                  "hasLike": null,
                  "hasMine": null,
                  "voteEndTime": null,
                  "totalVoteNum": null,
                  "voteStatus": null,
                  "celeb": null,
                  "newCeleb": null,
                  "recommendCategoryList": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionHomeResDto",
                QuestionHomeResDto(
                    qType = "qType-value",
                    id = 17L,
                    title = "title-value",
                    user = null,
                    imgList = emptyList(),
                ),
                """{"qType":"qType-value","id":17,"title":"title-value","user":null,"imgList":[]}""",
                QuestionHomeResDto(null, null, null, null, null),
                """{"qType":null,"id":null,"title":null,"user":null,"imgList":null}""",
            ),
            Arguments.of(
                "QuestionImgResDto",
                QuestionImgResDto(
                    imgUrl = "imgUrl-value",
                    description = "description-value",
                    voteNum = 17L,
                    votePercent = 17.5,
                    representFlag = true,
                    sortOrder = 17,
                ),
                """
                {
                  "imgUrl": "imgUrl-value",
                  "description": "description-value",
                  "voteNum": 17,
                  "votePercent": 17.5,
                  "representFlag": true,
                  "sortOrder": 17
                }
                """.trimIndent(),
                QuestionImgResDto(null, null, null, null, null, null),
                """
                {
                  "imgUrl": null,
                  "description": null,
                  "voteNum": null,
                  "votePercent": null,
                  "representFlag": null,
                  "sortOrder": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionItemResDto",
                QuestionItemResDto(
                    item = null,
                    description = "description-value",
                    voteNum = 17L,
                    votePercent = 17.5,
                    representFlag = true,
                    sortOrder = 17,
                ),
                """
                {
                  "item": null,
                  "description": "description-value",
                  "voteNum": 17,
                  "votePercent": 17.5,
                  "representFlag": true,
                  "sortOrder": 17
                }
                """.trimIndent(),
                QuestionItemResDto(null, null, null, null, null, null),
                """
                {
                  "item": null,
                  "description": null,
                  "voteNum": null,
                  "votePercent": null,
                  "representFlag": null,
                  "sortOrder": null
                }
                """.trimIndent(),
            ),
            Arguments.of(
                "QuestionPostResDto",
                QuestionPostResDto(id = 17L),
                """{"id":17}""",
                QuestionPostResDto(null),
                """{"id":null}""",
            ),
            Arguments.of(
                "QuestionVoteDataDto",
                QuestionVoteDataDto(voteNum = 17L, votePercent = 17.5),
                """{"voteNum":17,"votePercent":17.5}""",
                QuestionVoteDataDto(null, null),
                """{"voteNum":null,"votePercent":null}""",
            ),
        )

        @JvmStatic
        fun serializationExamples(): List<Arguments> = responseCases
    }
}
