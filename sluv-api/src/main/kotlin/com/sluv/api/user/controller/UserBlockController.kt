package com.sluv.api.user.controller

import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.api.user.service.UserBlockService
import com.sluv.common.annotation.CurrentUserId
import com.sluv.domain.user.dto.UserBlockDto
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/app/user")
class UserBlockController(
    private val userBlockService: UserBlockService
) {

    @PostMapping("/{userId}/block")
    fun postUserBlock(@CurrentUserId userId: Long?, @PathVariable(name = "userId") targetId: Long):
        ResponseEntity<SuccessResponse> {
        userBlockService.postUserBlock(userId, targetId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @GetMapping("/block")
    fun getUserBlock(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<UserBlockDto>?>> {
        val response = userBlockService.getUserBlock(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
