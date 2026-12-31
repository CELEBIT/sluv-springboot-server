package com.sluv.api.admin.controller

import com.sluv.api.admin.dto.request.AdminRequest
import com.sluv.api.admin.dto.request.AdminUserTokenRequest
import com.sluv.api.admin.dto.response.AdminResponse
import com.sluv.api.admin.dto.response.AdminUserTokenResponse
import com.sluv.api.admin.service.AdminService
import com.sluv.api.common.response.SuccessDataResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin")
class AdminController(
    private val adminService: AdminService
) {

    @PostMapping("/token")
    fun getUserTokenByAdmin(@RequestBody request: AdminUserTokenRequest):
        ResponseEntity<SuccessDataResponse<AdminUserTokenResponse?>> {
        val response = adminService.getUserTokenByAdmin(request)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @PostMapping("")
    fun saveAdmin(@RequestBody request: AdminRequest): ResponseEntity<SuccessDataResponse<AdminResponse?>> {
        val response = adminService.getAdminData(request)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
