package com.sluv.api.item.service

import com.sluv.domain.item.service.RecentItemDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemWithdrawService(
    private val recentItemDomainService: RecentItemDomainService,
    private val tempItemService: TempItemService
) {

    @Transactional
    fun withdrawItemByUserId(userId: Long?) {
        recentItemDomainService.deleteAllByUserId(userId)
        tempItemService.deleteAllTempItem(userId)
    }

}
