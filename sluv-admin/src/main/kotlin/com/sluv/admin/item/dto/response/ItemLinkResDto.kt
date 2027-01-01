package com.sluv.admin.item.dto.response

import com.sluv.domain.item.entity.ItemLink
import io.swagger.v3.oas.annotations.media.Schema

data class ItemLinkResDto(
    @field:Schema(description = "아이템 링크 URL")
    var itemLinkUrl: String? = null,
    @field:Schema(description = "아이템 링크 이름")
    var linkName: String? = null,
) {
    companion object {
        fun from(itemLink: ItemLink): ItemLinkResDto = ItemLinkResDto(
            itemLinkUrl = itemLink.itemLinkUrl,
            linkName = itemLink.linkName,
        )
    }
}
