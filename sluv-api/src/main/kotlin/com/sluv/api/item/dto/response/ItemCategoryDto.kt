package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.ItemCategory
import io.swagger.v3.oas.annotations.media.Schema
import java.io.Serializable

data class ItemCategoryDto(
    @field:Schema(description = "아이템 카테고리 Id")
    var id: Long?,
    @field:Schema(description = "아이템 상위 카테고리 Id")
    var parentId: Long?,
    @field:Schema(description = "아이템 카테고리 이름")
    var name: String?,
    @field:Schema(description = "아이템 상위 카테고리 이름")
    var parentName: String?,
) : Serializable {
    companion object {
        @JvmStatic
        fun from(itemCategory: ItemCategory): ItemCategoryDto {
            return ItemCategoryDto(
                itemCategory.id,
                when {
                    itemCategory.parent != null -> itemCategory.parent.id
                    else -> null
                },
                itemCategory.name,
                when {
                    itemCategory.parent != null -> itemCategory.parent.name
                    else -> null
                }
            )
        }

        private const val serialVersionUID: Long = -7695978295719405647L
    }
}
