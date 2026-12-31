package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.ItemCategory
import io.swagger.v3.oas.annotations.media.Schema

data class ItemCategoryChildResponseDto(
    @field:Schema(description = "하위 카테고리 Id")
    var id: Long? = null,
    @field:Schema(description = "하위 카테고리 이름")
    var name: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(itemCategory: ItemCategory): ItemCategoryChildResponseDto {
            return ItemCategoryChildResponseDto(itemCategory.id, itemCategory.name)
        }

    }
}
