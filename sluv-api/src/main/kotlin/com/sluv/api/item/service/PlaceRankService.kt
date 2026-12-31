package com.sluv.api.item.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.item.dto.request.PlaceRankReqDto
import com.sluv.api.item.dto.response.PlaceRankResDto
import com.sluv.domain.item.entity.PlaceRank
import com.sluv.domain.item.service.PlaceRankDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PlaceRankService(
    private val placeRankDomainService: PlaceRankDomainService,
    private val userDomainService: UserDomainService
) {

    @Transactional
    fun postPlace(userId: Long?, dto: PlaceRankReqDto) {
        val user = userDomainService.findById(userId)
        placeRankDomainService.savePlaceRank(user, dto.placeName)

    }

    @Transactional
    fun deleteAllPlace(userId: Long?) {
        placeRankDomainService.deleteAllByUserId(userId)
    }

    @Transactional
    fun deletePlace(userId: Long?, placeName: String?) {
        placeRankDomainService.deleteByUserIdAndPlace(userId, placeName)
    }

    @Transactional(readOnly = true)
    fun getRecentPlaceTop20(userId: Long?): List<PlaceRankResDto> {
        return placeRankDomainService.getRecentPlaceTop20(userId)
            .asSequence()
            .map { placeRank: PlaceRank -> PlaceRankResDto.from(placeRank) }
            .toUnmodifiableList()
    }

}
