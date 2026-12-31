package com.sluv.api.item.dto.response

import io.swagger.v3.oas.annotations.media.Schema

data class ItemPostResDto(@field:Schema(description = "아이템 Id") var itemId: Long? = null) {
    companion object {
        @JvmStatic
        fun from(itemId: Long?): ItemPostResDto {
            return ItemPostResDto(itemId)
        }

    }
}
