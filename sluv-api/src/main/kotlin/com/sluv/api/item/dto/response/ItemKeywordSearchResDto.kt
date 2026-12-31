package com.sluv.api.item.dto.response

import com.sluv.domain.item.entity.Item
import io.swagger.v3.oas.annotations.media.Schema

data class ItemKeywordSearchResDto(
    @field:Schema(description = "아이템 Id")
    var itemId: Long? = null,
    @field:Schema(description = "아이템의 브랜드 이름")
    var brandName: String? = null,
    @field:Schema(description = "아이템의 이름")
    var itemName: String? = null,
    @field:Schema(description = "아이템 상위 카테고리")
    var parentCategoryName: String? = null,
    @field:Schema(description = "아이템 하위 카테고리")
    var childCategoryName: String? = null,
) {
    companion object {
        @JvmStatic
        fun from(item: Item): ItemKeywordSearchResDto {
            return ItemKeywordSearchResDto(
                item.id,
                when {
                    item.brand != null -> item.brand.brandKr
                    else -> item.newBrand.brandName
                },
                item.name, when {
                    item.category.parent != null -> item.category.parent.name
                    else -> null
                }, item.category.name
            )
        }

    }
}
