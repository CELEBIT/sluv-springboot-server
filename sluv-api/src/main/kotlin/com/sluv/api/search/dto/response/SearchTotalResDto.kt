package com.sluv.api.search.dto.response

import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.question.dto.QuestionSimpleResDto
import com.sluv.domain.user.dto.UserSearchInfoDto
import io.swagger.v3.oas.annotations.media.Schema

data class SearchTotalResDto(
    @field:Schema(description = "조회된 item 리스트")
    var itemList: List<ItemSimpleDto?>? = null,
    @field:Schema(description = "조회된 Question 리스트")
    var questionList: List<QuestionSimpleResDto?>? = null,
    @field:Schema(description = "조회된 User 리스트")
    var userList: List<UserSearchInfoDto?>? = null,
) {
    companion object {
        @JvmStatic
        fun of(itemList: List<ItemSimpleDto?>?, questionList: List<QuestionSimpleResDto?>?, userList: List<UserSearchInfoDto?>?): SearchTotalResDto {
            return SearchTotalResDto(itemList, questionList, userList)
        }
    }
}
