package com.sluv.api.item.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.item.dto.response.HashtagPostResponseDto
import com.sluv.api.item.dto.request.HashtagRequestDto
import com.sluv.api.item.dto.response.HashtagResponseDto
import com.sluv.api.item.helper.HashtagHelper
import com.sluv.domain.item.dto.hashtag.HashtagCountDto
import com.sluv.domain.item.service.hashtag.HashtagDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class HashtagService(
    private val hashtagDomainService: HashtagDomainService,
    private val hashtagHelper: HashtagHelper
) {

    @Transactional(readOnly = true)
    fun getHashtag(name: String?, pageable: Pageable?): PaginationResponse<HashtagResponseDto>? {
        val hashtagPage = hashtagDomainService.findAllByContent(name, pageable)
        val dtoList = hashtagPage
            .asSequence().map { dto: HashtagCountDto ->
                hashtagHelper.convertHashtagCountDtoToHashtagResponseDto(dto)
            }.toUnmodifiableList()
        return PaginationResponse.of(hashtagPage, dtoList)
    }

    @Transactional
    fun postHashtag(requestDto: HashtagRequestDto): HashtagPostResponseDto? {

        // 해당 Hashtag가 있는지 검색
        val hashtag = hashtagDomainService.findByContent(requestDto.hashtagContent)

        //있다면 해당 Hashtag를 반환
        when {
            hashtag.isPresent -> {
                return HashtagPostResponseDto.from(hashtag.get())
            }

            else -> { // 없다면 등록 후 반환
                val save = hashtagDomainService.saveHashtag(requestDto.hashtagContent)
                return HashtagPostResponseDto.from(save)
            }
        }

    }

}
