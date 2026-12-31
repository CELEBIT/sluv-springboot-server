package com.sluv.api.celeb.service

import com.sluv.domain.celeb.repository.InterestedCelebRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CelebWithdrawService(
    private val interestedCelebRepository: InterestedCelebRepository
) {

    @Transactional
    fun withdrawInterestedCelebByUserId(userId: Long?) {
        interestedCelebRepository.deleteAllByUserId(userId)
    }

}
