package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.ItemCategory
import io.swagger.v3.oas.annotations.media.Schema

data class ItemCategoryParentResponseDto(
    @field:Schema(description = "상위 카테고리 Id")
    var id: Long? = null,
    @field:Schema(description = "상위 카테고리 이름")
    var name: String? = null,
    @field:Schema(description = "하위 카테고리 목록")
    var subCategoryList: List<ItemCategoryChildResponseDto?>? = null,
) {
    companion object {
        @JvmStatic
        fun of(itemCategory: ItemCategory, subCategoryList: List<ItemCategoryChildResponseDto>?):
            ItemCategoryParentResponseDto {

            return ItemCategoryParentResponseDto(
                itemCategory.id,
                itemCategory.name,
                subCategoryList
            )
        }

    }
}
