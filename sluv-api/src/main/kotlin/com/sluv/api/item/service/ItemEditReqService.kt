package com.sluv.api.item.service

import com.sluv.api.item.dto.request.ItemEditReqDto
import com.sluv.api.item.dto.response.ItemEditReqResponseDto
import com.sluv.domain.item.exception.ItemOwnerNotMatchException
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemEditReqDomainService
import com.sluv.domain.user.service.UserDomainService
import com.sluv.infra.alarm.service.ItemAlarmService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ItemEditReqService(
    private val itemEditReqDomainService: ItemEditReqDomainService,
    private val itemDomainService: ItemDomainService,
    private val itemAlarmService: ItemAlarmService,
    private val userDomainService: UserDomainService
) {

    @Transactional
    fun postItemEdit(userId: Long?, itemId: Long?, dto: ItemEditReqDto) {
        val item = itemDomainService.findById(itemId)
        val user = userDomainService.findById(userId)
        val itemEditReq = itemEditReqDomainService.saveItemEditReq(
            user, item, dto.reason,
            dto.content
        )
        itemAlarmService.sendAlarmAboutItemEdit(user.id, item.id, itemEditReq.id)
    }

    @Transactional(readOnly = true)
    fun getItemEdit(userId: Long?, editReqId: Long?): ItemEditReqResponseDto? {
        val itemEditReq = itemEditReqDomainService.findItemEditReqByIdWithItem(editReqId)
        val itemUser = itemEditReq.item.user
        if (itemUser.id != userId) {
            throw ItemOwnerNotMatchException()
        }

        val itemSimpleDto = itemDomainService.getItemSimpleDto(
            null,
            java.util.List.of(itemEditReq.item)
        ).get(0)
        return ItemEditReqResponseDto.of(itemSimpleDto, itemEditReq.content)
    }

}
