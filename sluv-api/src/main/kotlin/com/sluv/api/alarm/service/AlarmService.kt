package com.sluv.api.alarm.service

import com.sluv.api.alarm.dto.response.AlarmCheckResponse
import com.sluv.api.alarm.dto.response.AlarmResponse
import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.api.common.response.PaginationResponse
import com.sluv.domain.alarm.dto.AlarmImages
import com.sluv.domain.alarm.entity.Alarm
import com.sluv.domain.alarm.service.AlarmDomainService
import com.sluv.domain.item.service.ItemImgDomainService
import com.sluv.domain.question.dto.QuestionImgSimpleDto
import com.sluv.domain.question.service.QuestionImgDomainService
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AlarmService(
    private val alarmDomainService: AlarmDomainService,
    private val itemImgDomainService: ItemImgDomainService,
    private val questionImgDomainService: QuestionImgDomainService
) {

    @Transactional(readOnly = true)
    fun getAlarmsByUserId(userId: Long?, pageable: Pageable?): PaginationResponse<AlarmResponse?>? {
        val alarmPage = alarmDomainService.findAllByUserId(userId, pageable)
        val content =
            alarmPage.asSequence().map({ alarm -> AlarmResponse.of(alarm, getAlarmImages(alarm)) })
                .toUnmodifiableList()
        return PaginationResponse.of(alarmPage, content)
    }

    private fun getAlarmImages(alarm: Alarm): AlarmImages {
        var images: List<QuestionImgSimpleDto> = mutableListOf()
        var useImageUrl: String? = null
        if (alarm.sender != null) {
            useImageUrl = alarm.sender.profileImgUrl
        }
        if (alarm.item != null) {
            val mainImg = itemImgDomainService.findMainImg(alarm.item.id)
            (images as MutableList<QuestionImgSimpleDto>).add(QuestionImgSimpleDto.of(mainImg))
        }
        if (alarm.question != null) {
            images = questionImgDomainService.findAllByQuestionId(alarm.question.id).asSequence()
                .map(QuestionImgSimpleDto::of).toUnmodifiableList()
        }
        return AlarmImages.of(images, useImageUrl)
    }

    @Transactional
    fun patchAlarmStatusToRead(userId: Long?, alarmId: Long?) {
        alarmDomainService.patchAlarmStatusToRead(userId, alarmId)
    }

    @Transactional
    fun deleteAlarm(userId: Long?, alarmId: Long?) {
        alarmDomainService.deleteAlarm(userId, alarmId)
    }

    @Transactional
    fun deleteAllAlarm(useId: Long?) {
        alarmDomainService.deleteAllAlarm(useId)
    }

    @Transactional(readOnly = true)
    fun checkAlarmAllRead(userId: Long?): AlarmCheckResponse {
        val isAllRead = alarmDomainService.checkAllRead(userId)
        return AlarmCheckResponse.from(isAllRead)
    }

}
