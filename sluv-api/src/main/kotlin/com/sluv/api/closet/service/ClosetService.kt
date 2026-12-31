package com.sluv.api.closet.service

import com.sluv.api.closet.dto.request.ClosetRequest
import com.sluv.api.closet.dto.response.ClosetListCountResponse
import com.sluv.api.closet.dto.response.ClosetNameCheckResponse
import com.sluv.api.closet.dto.response.ClosetResponse
import com.sluv.api.closet.mapper.ClosetMapper
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.closet.dto.ClosetCountDto
import com.sluv.domain.closet.entity.Closet
import com.sluv.domain.closet.exception.BasicClosetDeleteException
import com.sluv.domain.closet.service.ClosetDomainService
import com.sluv.domain.item.service.ItemScrapDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.exception.UserNotMatchedException
import com.sluv.domain.user.service.UserDomainService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ClosetService(
    private val userDomainService: UserDomainService,
    private val closetDomainService: ClosetDomainService,
    private val itemScrapDomainService: ItemScrapDomainService
) {

    /**
     * 유저의 옷장 목록 조회
     */
    @Transactional(readOnly = true)
    fun getClosetList(userId: Long?): ClosetListCountResponse? {
        val user = userDomainService.findById(userId)
        val closetResponses = closetDomainService.getUserClosetList(user)
            .asSequence()
            .map { countDto: ClosetCountDto ->
                ClosetResponse.of(
                    countDto.closet,
                    countDto.itemCount
                )
            }
            .toUnmodifiableList()
        val closetCount = closetDomainService.countByUserId(userId)
        return ClosetListCountResponse.of(closetCount, closetResponses)
    }

    /**
     * 옷장 생성 전 이름 중복 체크
     */
    @Transactional(readOnly = true)
    fun checkClosetNameDuplicated(name: String, closetId: Long?): ClosetNameCheckResponse? {
        val isDuplicated = closetDomainService.checkDuplicate(name, closetId)
        return ClosetNameCheckResponse.from(isDuplicated)
    }

    /**
     * 신규 유저 생성 시 기본 옷장 생성
     */
    @Transactional
    fun postBasicCloset(user: User?) {
        closetDomainService.saveBasicCloset(user)
    }

    /**
     * 옷장 생성
     */
    @Transactional
    fun postCloset(userId: Long?, dto: ClosetRequest) {
        val user = userDomainService.findById(userId)
        ClosetService.log.info("옷장 생성 - 사용자: {}, 이름: {}", userId, dto.name)
        val closetDomainDto = ClosetMapper.toClosetDomainDto(dto)
        closetDomainService.saveCloset(Closet.toEntity(user, closetDomainDto))
    }

    /**
     * 옷장 정보 변경
     */
    @Transactional
    fun patchCloset(userId: Long?, closetId: Long?, dto: ClosetRequest) {
        log.info("옷장 변경 - 사용자: {} ", userId)
        val closet = closetDomainService.findById(closetId)
        ensureClosetOwner(closet, userId, PATCH_OWNER_MISMATCH)

        val data = ClosetMapper.toClosetDomainDto(dto)
        closetDomainService.changeClosetData(closet, data)
    }

    /**
     * 옷장 삭제
     */
    @Transactional
    fun deleteCloset(userId: Long?, closetId: Long?) {
        val closet = closetDomainService.findById(closetId)
        ensureClosetOwner(closet, userId)
        ensureDeletableCloset(closet)

        log.info("ItemScrap Delete By Closet Id: {}", closet.id)
        itemScrapDomainService.deleteAllByClosetId(closet.id)
        log.info("Delete Closet Id: {}", closet.id)
        closetDomainService.deleteById(closet.id)
    }

    private fun ensureClosetOwner(closet: Closet, userId: Long?, message: String = OWNER_MISMATCH) {
        val owner = closet.user
        val ownerId = owner.id ?: throw NullPointerException()
        if (ownerId == userId) return

        log.info(message, userId, ownerId)
        throw UserNotMatchedException()
    }

    private fun ensureDeletableCloset(closet: Closet) {
        val isBasic = closet.basicFlag ?: throw NullPointerException()
        if (isBasic) {
            log.info("Closet Id {} is Basic Closet", closet.id)
            throw BasicClosetDeleteException()
        }
    }

    companion object {
        private const val OWNER_MISMATCH = "User did Not Matched. User Id: {}, Closet Owner Id : {}"
        private const val PATCH_OWNER_MISMATCH = "옷장 변경 실패 - 사용자: {}, 옷장 주인: {}"

        private val log: Logger =
            LoggerFactory.getLogger(ClosetService::class.java)

    }
}
