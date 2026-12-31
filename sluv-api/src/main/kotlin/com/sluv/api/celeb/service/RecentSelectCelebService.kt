package com.sluv.api.celeb.service

import com.sluv.api.celeb.dto.request.RecentSelectCelebRequest
import com.sluv.domain.celeb.entity.RecentSelectCeleb
import com.sluv.domain.celeb.service.CelebDomainService
import com.sluv.domain.celeb.service.NewCelebDomainService
import com.sluv.domain.celeb.service.RecentSelectCelebDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RecentSelectCelebService(
    private val userDomainService: UserDomainService,
    private val celebDomainService: CelebDomainService,
    private val newCelebDomainService: NewCelebDomainService,
    private val recentSelectCelebDomainService: RecentSelectCelebDomainService
) {

    @Transactional
    fun postRecentSelectCeleb(userId: Long?, dto: RecentSelectCelebRequest) {
        val user = userDomainService.findById(userId)
        val celeb = celebDomainService.findByIdOrNull(dto.celebId)
        val newCeleb = newCelebDomainService.findByNewCelebIdOrNull(dto.newCelebId)
        recentSelectCelebDomainService.saveRecentSelectCeleb(RecentSelectCeleb.toEntity(user, celeb, newCeleb))
    }

    @Transactional
    fun deleteAllRecentSelectCeleb(userId: Long?) {
        recentSelectCelebDomainService.deleteAllByUserId(userId)
    }

    @Transactional
    fun deleteRecentSelectCeleb(userId: Long?, celebId: Long?, flag: String) {
        when {
            flag.equals("Y") -> {
                recentSelectCelebDomainService.deleteByUserIdAndCelebId(userId, celebId)
            }

            else -> {
                recentSelectCelebDomainService.deleteByUserIdAndNewCelebId(userId, celebId)
            }
        }
    }

}
