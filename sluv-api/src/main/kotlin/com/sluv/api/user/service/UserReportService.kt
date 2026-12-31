package com.sluv.api.user.service

import com.sluv.api.user.dto.request.UserReportReqDto
import com.sluv.domain.user.exception.UserReportDuplicateException
import com.sluv.domain.user.service.UserDomainService
import com.sluv.domain.user.service.UserReportDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserReportService(
    private val userDomainService: UserDomainService,
    private val userReportDomainService: UserReportDomainService
) {

    @Transactional
    fun postUserReport(userId: Long?, targetId: Long?, dto: UserReportReqDto) {
        // 피신고자 검색
        val user = userDomainService.findById(userId)
        val target = userDomainService.findById(targetId)

        // 신고 중복여부 확인
        val existence = userReportDomainService.findExistence(user, target)

        // 중복 신고라면 Exception 발생
        when {
            existence -> {
                throw UserReportDuplicateException()
            }

            else -> {
                // 중복이 아니라면 신고 접수
                userReportDomainService.saveUserReport(user, target, dto.reason, dto.content)
            }
        }
    }
}
