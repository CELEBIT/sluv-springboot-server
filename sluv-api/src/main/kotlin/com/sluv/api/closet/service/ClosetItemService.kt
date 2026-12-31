package com.sluv.api.closet.service

import com.sluv.api.closet.dto.request.ClosetItemSelectRequest
import com.sluv.api.closet.dto.response.ClosetDetailResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.enums.ClosetStatus
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.dto.ItemSimpleDto
import com.sluv.domain.item.service.ItemDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.user.exception.UserNotMatchedException
import com.sluv.domain.user.service.UserDomainService
import java.util.function.Consumer
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ClosetItemService(
    private val userDomainService: UserDomainService,
    private val itemDomainService: ItemDomainService,
    private val itemScrapDomainService: ItemScrapDomainService,
    private val closetDomainService: ClosetDomainService
) {

    /**
     * 옷장 상세 조회
     */
    @Transactional(readOnly = true)
    fun getClosetDetails(userId: Long?, closetId: Long?, pageable: Pageable?): ClosetDetailResponse<ItemSimpleDto>? {
        val closet = closetDomainService.findById(closetId)
        ensureClosetReadable(closet, userId)
        val page = itemDomainService.getClosetItems(closet, pageable)

        return ClosetDetailResponse.of(page, closet)
    }

    /**
     * 아이템 스크랩
     */
    @Transactional
    fun postItemScrapToCloset(userId: Long?, itemId: Long?, closetId: Long?) {
        val item = itemDomainService.findById(itemId)
        val closet = closetDomainService.findById(closetId)
        ensureClosetOwner(closet, userId)

        log.info("Save ItemScrap with item Id: {}, Closet Id {}", item.id, closet.id)
        val saved = itemScrapDomainService.saveItemScrap(item, closet)
        log.info("Save Success with ItemScrap Id: {}", saved.id)
    }

    /**
     * 아이템 스크랩 취소
     */
    @Transactional
    fun deleteItemScrapFromCloset(userId: Long?, itemId: Long?) {
        val user = userDomainService.findById(userId)
        val closetList = closetDomainService.findAllByUserId(user.id)

        ClosetItemService.log.info("DELETE ItemScrap {}", itemId)
        closetList.forEach(Consumer { closet: Closet ->
            itemScrapDomainService.deleteByClosetIdAndItemId(closet.id, itemId)
        })
    }

    /**
     * 옷장에서 선택한 아이템 삭제
     */
    @Transactional
    fun removeSelectItemInCloset(userId: Long?, closetId: Long?, dto: ClosetItemSelectRequest) {
        val closet = closetDomainService.findById(closetId)
        ensureClosetOwner(closet, userId)
        val itemIds = dto.itemList ?: throw NullPointerException()

        itemIds.forEach { itemId ->
            log.info("Delete Item {}, from Closet {}", itemId, closet.id)
            itemScrapDomainService.deleteByClosetIdAndItemId(closet.id, itemId)
        }
    }

    /**
     * 특정 옷장에 있는 아이템을 다른 옷장으로 이동
     */
    @Transactional
    fun moveItemInCloset(userId: Long?, fromClosetId: Long?, toClosetId: Long?, dto: ClosetItemSelectRequest) {
        val from = closetDomainService.findById(fromClosetId)
        val to = closetDomainService.findById(toClosetId)
        ensureClosetOwner(from, userId, FROM_OWNER_MISMATCH)
        ensureClosetOwner(to, userId, TO_OWNER_MISMATCH)

        val itemIds = dto.itemList ?: throw NullPointerException()
        val scraps = itemIds.asSequence().map { itemId ->
            itemScrapDomainService.findByClosetIdAndItemId(fromClosetId, itemId)
        }.toUnmodifiableList()

        scraps.forEach { scrap -> scrap.changeCloset(to) }
    }

    private fun ensureClosetReadable(closet: Closet, userId: Long?) {
        val status = closet.closetStatus ?: throw NullPointerException()
        if (status == ClosetStatus.PRIVATE) ensureClosetOwner(closet, userId)
    }

    private fun ensureClosetOwner(closet: Closet, userId: Long?, message: String = OWNER_MISMATCH) {
        val owner = closet.user
        val ownerId = owner.id ?: throw NullPointerException()
        if (ownerId == userId) return

        log.info(message, userId, ownerId)
        throw UserNotMatchedException()
    }

    companion object {
        private const val OWNER_MISMATCH = "User did Not Matched. User Id: {}, Closet Owner Id : {}"
        private const val FROM_OWNER_MISMATCH = "User did Not Matched. User Id: {}, fromCloset Owner Id : {}"
        private const val TO_OWNER_MISMATCH = "User did Not Matched. User Id: {}, toCloset Owner Id : {}"

        private val log: Logger =
            LoggerFactory.getLogger(ClosetItemService::class.java)

    }
}
