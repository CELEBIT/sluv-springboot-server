package com.sluv.api.item.service

import com.sluv.api.item.dto.request.ItemReportReqDto
import com.sluv.domain.item.exception.ItemReportDuplicateException
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemReportDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemReportService(
    private val itemReportDomainService: ItemReportDomainService,
    private val itemDomainService: ItemDomainService,
    private val userDomainService: UserDomainService
) {

    @Transactional
    fun postItemReport(userId: Long?, itemId: Long?, dto: ItemReportReqDto) {
        val user = userDomainService.findById(userId)

        // 신고대상 Item 검색.
        val item = itemDomainService.findById(itemId)

        // 신고 중복여부 확인
        val existence = itemReportDomainService.findExistence(user, item)

        // 중복 신고라면 Exception 발생
        when {
            existence -> {
                throw ItemReportDuplicateException()
            }

            else -> {
                // 중복이 아니라면 신고 접수
                itemReportDomainService.saveItemReport(item, user, dto.reason, dto.content)
            }
        }
    }

}
