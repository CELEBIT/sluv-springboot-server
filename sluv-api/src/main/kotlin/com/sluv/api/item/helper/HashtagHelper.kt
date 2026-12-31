package com.sluv.api.item.helper

import com.sluv.api.item.dto.response.HashtagResponseDto
import com.sluv.domain.item.dto.hashtag.HashtagCountDto
import org.springframework.stereotype.Component

@Component
class HashtagHelper {

    fun convertHashtagCountDtoToHashtagResponseDto(dto: HashtagCountDto): HashtagResponseDto {
        return HashtagResponseDto.of(dto.hashtag, dto.count)
    }

}
