package com.sluv.api.user.service

import com.sluv.api.item.service.TempItemService
import com.sluv.domain.celeb.service.InterestedCelebDomainService
import com.sluv.domain.item.service.RecentItemDomainService
import com.sluv.domain.question.service.RecentQuestionDomainService
import com.sluv.domain.user.service.FollowDomainService
import com.sluv.domain.user.service.UserReportStackDomainService
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserWithdrawDataService(
    private val userReportStackDomainService: UserReportStackDomainService,
    private val recentItemDomainService: RecentItemDomainService,
    private val tempItemService: TempItemService,
    private val recentQuestionDomainService: RecentQuestionDomainService,
    private val followDomainService: FollowDomainService,
    private val interestedCelebDomainService: InterestedCelebDomainService
) {

    @Async
    @Transactional
    fun withdrawItemByUserId(userId: Long?) {
        recentItemDomainService.deleteAllByUserId(userId)
        tempItemService.deleteAllTempItem(userId)
    }

    @Async
    @Transactional
    fun withdrawQuestionByUserId(userId: Long?) {
        recentQuestionDomainService.deleteAllByUserId(userId)
    }

    @Async
    @Transactional
    fun withdrawFollowByUserId(userId: Long?) {
        followDomainService.deleteFolloweeByUserId(userId)
        followDomainService.deleteFollowerByUserId(userId)
    }

    @Async
    @Transactional
    fun withdrawCelebByUserId(userId: Long?) {
        interestedCelebDomainService.deleteAllByUserId(userId)
    }

    @Async
    @Transactional
    fun withdrawUserByUserId(userId: Long?) {
        userReportStackDomainService.deleteAllByReportedId(userId)
    }
}
