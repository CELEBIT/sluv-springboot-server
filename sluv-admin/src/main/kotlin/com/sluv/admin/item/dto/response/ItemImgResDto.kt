package com.sluv.admin.item.dto.response

import com.sluv.domain.item.entity.ItemImg
import io.swagger.v3.oas.annotations.media.Schema

data class ItemImgResDto(
    @field:Schema(description = "아이템 이미지 URL")
    var imgUrl: String? = null,
    @field:Schema(description = "대표 이미지 여부(true or false)")
    var representFlag: Boolean? = null,
    @field:Schema(description = "이미지 순서")
    var sortOrder: Int? = null,
) {
    companion object {
        fun from(itemImg: ItemImg): ItemImgResDto = ItemImgResDto(
            imgUrl = itemImg.itemImgUrl,
            representFlag = itemImg.representFlag,
            sortOrder = itemImg.sortOrder,
        )
    }
}
