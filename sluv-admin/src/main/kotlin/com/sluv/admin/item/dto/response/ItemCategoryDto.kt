package com.sluv.admin.item.dto.response

import com.sluv.domain.item.entity.ItemCategory
import io.swagger.v3.oas.annotations.media.Schema

data class ItemCategoryDto(
    @field:Schema(description = "아이템 카테고리 Id")
    var id: Long? = null,
    @field:Schema(description = "아이템 상위 카테고리 Id")
    var parentId: Long? = null,
    @field:Schema(description = "아이템 카테고리 이름")
    var name: String? = null,
    @field:Schema(description = "아이템 상위 카테고리 이름")
    var parentName: String? = null,
) {
    companion object {
        fun from(itemCategory: ItemCategory): ItemCategoryDto = ItemCategoryDto(
            id = itemCategory.id,
            name = itemCategory.name,
            parentId = itemCategory.parent?.id,
            parentName = itemCategory.parent?.name,
        )
    }
}
