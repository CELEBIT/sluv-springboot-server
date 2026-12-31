package com.sluv.api.closet.mapper

import com.sluv.api.closet.dto.request.ClosetRequest
import com.sluv.domain.closet.dto.ClosetDomainDto

class ClosetMapper {
    companion object {
        @JvmStatic
        fun toClosetDomainDto(dto: ClosetRequest): ClosetDomainDto {
            return ClosetDomainDto.of(dto.name, dto.coverImgUrl, dto.closetStatus, dto.colorScheme)
        }
    }
}
