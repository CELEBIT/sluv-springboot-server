package com.sluv.api.alarm.controller

import com.sluv.api.alarm.dto.response.AlarmCheckResponse
import com.sluv.api.alarm.dto.response.AlarmResponse
import com.sluv.api.alarm.service.AlarmService
import com.sluv.api.common.response.PaginationResponse
import com.sluv.api.common.response.SuccessDataResponse
import com.sluv.api.common.response.SuccessResponse
import com.sluv.common.annotation.CurrentUserId
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RequestMapping("/app/alarm")
@RestController
class AlarmController(
    private val alarmService: AlarmService
) {

    @GetMapping("")
    fun getAlarms(@CurrentUserId userId: Long?, pageable: Pageable?):
        ResponseEntity<SuccessDataResponse<PaginationResponse<AlarmResponse?>?>> {
        val response = alarmService.getAlarmsByUserId(userId, pageable)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

    @PatchMapping("/read")
    fun pathAlarmStatusToRead(@CurrentUserId userId: Long?, @RequestParam alarmId: Long):
        ResponseEntity<SuccessResponse> {
        alarmService.patchAlarmStatusToRead(userId, alarmId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @DeleteMapping("/{alarmId}")
    fun deleteAlarm(@CurrentUserId userId: Long?, @PathVariable("alarmId") alarmId: Long):
        ResponseEntity<SuccessResponse> {
        alarmService.deleteAlarm(userId, alarmId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @DeleteMapping("/all")
    fun deleteAllAlarm(@CurrentUserId userId: Long?): ResponseEntity<SuccessResponse> {
        alarmService.deleteAllAlarm(userId)
        return ResponseEntity.ok().body(SuccessResponse.create())
    }

    @GetMapping("/check")
    fun checkAlarmAllRead(@CurrentUserId userId: Long?): ResponseEntity<SuccessDataResponse<AlarmCheckResponse?>> {
        val response = alarmService.checkAlarmAllRead(userId)
        return ResponseEntity.ok().body(SuccessDataResponse.from(response))
    }

}
