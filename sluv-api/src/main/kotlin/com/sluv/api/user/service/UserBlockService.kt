package com.sluv.api.user.service

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.user.dto.UserBlockDto
import com.sluv.domain.user.entity.UserBlock
import com.sluv.domain.user.service.UserBlockDomainService
import com.sluv.domain.user.service.UserDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserBlockService(
    private val userDomainService: UserDomainService,
    private val userBlockDomainService: UserBlockDomainService
) {

    @Transactional
    fun postUserBlock(userId: Long?, targetId: Long?) {
        val user = userDomainService.findById(userId)
        val targetUser = userDomainService.findById(targetId)
        val blockStatus = userBlockDomainService.getBlockStatus(user, targetUser)

        when {
            blockStatus -> {
                userBlockDomainService.deleteUserBlock(user, targetUser)
            }

            else -> {
                userBlockDomainService.postUserBlock(UserBlock.toEntity(user, targetUser))
            }
        }

    }

    @Transactional(readOnly = true)
    fun getUserBlock(userId: Long?, pageable: Pageable?): PaginationResponse<UserBlockDto>? {
        val user = userDomainService.findById(userId)

        val blockUserPage = userBlockDomainService.getUserBlockPage(user.id, pageable)

        val content = blockUserPage.content.asSequence()
            .map { userBlock: UserBlock -> UserBlockDto.of(userBlock.blockedUser, true) }
            .toUnmodifiableList()

        return PaginationResponse.of(blockUserPage, content)
    }
}
