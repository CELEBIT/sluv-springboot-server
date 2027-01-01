package com.sluv.admin.user.service

import com.sluv.admin.common.collection.toUnmodifiableList
import com.sluv.admin.common.response.PaginationResponse
import com.sluv.admin.user.dto.response.HotUserResDto
import com.sluv.admin.user.dto.response.UserAccountCountResDto
import com.sluv.admin.user.dto.response.UserAdminInfoDto
import com.sluv.admin.user.dto.response.UserCountByCategoryResDto
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.enums.UserStatus
import com.sluv.domain.user.service.UserDomainService
import java.time.LocalDateTime
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userDomainService: UserDomainService
) {
    @Transactional(readOnly = true)
    fun getAllUserInfo(pageable: Pageable): PaginationResponse<UserAdminInfoDto> = getAllUserInfo(pageable, null)

    @Transactional(readOnly = true)
    fun getAllUserInfo(pageable: Pageable, userStatus: UserStatus?): PaginationResponse<UserAdminInfoDto> {
        val page = userDomainService.getAllUserInfo(pageable, userStatus)
        val content = page.content.asSequence().map { UserAdminInfoDto.from(it) }.toUnmodifiableList()
        return PaginationResponse.of(page, content)
    }

    @Transactional
    fun updateUserStatus(userId: Long?, userStatus: UserStatus?) {
        val user = userDomainService.findById(userId)
        user.changeUserStatus(userStatus)
    }

    @Transactional(readOnly = true)
    fun getUserCountByGender(): UserCountByCategoryResDto {
        val users = userDomainService.findAll()
        val counts = users.groupingBy { (it.gender ?: throw NullPointerException()) }.foldTo(
            hashMapOf(),
            0L,
        ) { count, _ -> count + 1 }
        return UserCountByCategoryResDto.of(counts, users.size.toLong())
    }

    @Transactional(readOnly = true)
    fun getUserCountByAge(): UserCountByCategoryResDto {
        val users = userDomainService.findAll()
        val counts = users.groupingBy { (it.ageRange ?: throw NullPointerException()) }.foldTo(
            hashMapOf(),
            0L,
        ) { count, _ -> count + 1 }
        return UserCountByCategoryResDto.of(counts, users.size.toLong())
    }

    @Transactional(readOnly = true)
    fun getTop3HotUser(): List<HotUserResDto> =
        userDomainService.getTop3HotUser().asSequence().map { HotUserResDto.from(it) }.toUnmodifiableList()

    @Transactional(readOnly = true)
    fun getUserAccountCount(): UserAccountCountResDto {
        val now = LocalDateTime.now()
        val records = userDomainService.findAll()
        val recentCount = records.count { it.createdAt.isAfter(now.minusMonths(1)) }.toLong()
        val graph = countGraph(now, records)
        return UserAccountCountResDto.of(records.size.toLong(), recentCount, graph)
    }

    private fun countGraph(now: LocalDateTime, records: List<User>): List<Long> =
        (10 downTo 1).mapTo(mutableListOf()) { week ->
            val start = now.minusWeeks(week.toLong())
            val end = now.minusWeeks((week - 1).toLong())
            records.count { it.createdAt.isAfter(start) && it.createdAt.isBefore(end) }.toLong()
        }
}
