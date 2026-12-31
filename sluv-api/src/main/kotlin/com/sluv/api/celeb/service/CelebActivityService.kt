package com.sluv.api.celeb.service

import com.sluv.api.celeb.dto.response.CelebActivityResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.celeb.service.CelebActivityDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CelebActivityService(
    private val celebActivityDomainService: CelebActivityDomainService
) {

    @Transactional(readOnly = true)
    fun getCelebActivity(celebId: Long?): List<CelebActivityResponse?>? {
        return celebActivityDomainService.findAllByCelebId(celebId).asSequence().map({ celebActivity ->
            CelebActivityResponse.from(celebActivity)
        }).toUnmodifiableList()
    }

}
