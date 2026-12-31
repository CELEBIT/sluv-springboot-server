package com.sluv.api.admin.service

import com.sluv.api.admin.dto.request.AdminRequest
import com.sluv.api.admin.dto.request.AdminUserTokenRequest
import com.sluv.api.admin.dto.response.AdminResponse
import com.sluv.api.admin.dto.response.AdminUserTokenResponse
import com.sluv.api.common.utils.PasswordEncoderUtil
import com.sluv.domain.admin.service.AdminDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminService(
    private val adminDomainService: AdminDomainService
) {

    @Transactional(readOnly = true)
    fun getUserTokenByAdmin(request: AdminUserTokenRequest): AdminUserTokenResponse {
        val dbPassword = adminDomainService.getAdminPasswordByEmail(request.email)
        val isMatched = PasswordEncoderUtil.matches(request.password, dbPassword)
        val accessToken = adminDomainService.getUserTokenByAdmin(isMatched, request.userId)
        return AdminUserTokenResponse.from(accessToken)
    }

    @Transactional(readOnly = true)
    fun getAdminData(request: AdminRequest): AdminResponse {
        val encodedPassword = PasswordEncoderUtil.encodePassword(request.password)
        return AdminResponse.of(request.email, encodedPassword)
    }

}
