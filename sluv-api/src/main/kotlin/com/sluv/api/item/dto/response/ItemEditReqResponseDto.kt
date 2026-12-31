package com.sluv.api.item.dto.response

import com.sluv.domain.item.dto.ItemSimpleDto

data class ItemEditReqResponseDto(val itemSimpleDto: ItemSimpleDto? = null, val content: String? = null) {
    companion object {
        @JvmStatic
        fun of(itemSimpleDto: ItemSimpleDto?, content: String?): ItemEditReqResponseDto {
            return ItemEditReqResponseDto(itemSimpleDto, content)
        }

    }
}
