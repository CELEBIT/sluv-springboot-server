package com.sluv.api.alarm.dto.response

import com.sluv.domain.alarm.dto.AlarmImages
import com.sluv.domain.alarm.entity.Alarm
import com.sluv.domain.alarm.enums.AlarmStatus
import com.sluv.domain.question.dto.QuestionImgSimpleDto
import java.time.LocalDateTime

data class AlarmResponse(
    var alarmId: Long? = null,
    var title: String? = null,
    var body: String? = null,
    var type: String? = null,
    var itemId: Long? = null,
    var questionId: Long? = null,
    var commentId: Long? = null,
    var followerId: Long? = null,
    var itemEditReqId: Long? = null,
    var images: List<QuestionImgSimpleDto?>? = null,
    var userImageUrl: String? = null,
    var itemEditType: String? = null,
    var cratedAt: LocalDateTime? = null,
    var alarmStatus: AlarmStatus? = null,
) {
    companion object {
        @JvmStatic
        fun of(alarm: Alarm, alarmImages: AlarmImages): AlarmResponse {
            val response = AlarmResponse()
            copyAlarmTargets(response, alarm)
            copyAlarmText(response, alarm)
            response.images = alarmImages.images
            response.userImageUrl = alarmImages.userImageUrl
            response.cratedAt = alarm.createdAt
            response.alarmStatus = alarm.alarmStatus

            return response
        }

        private fun copyAlarmText(response: AlarmResponse, alarm: Alarm) {
            response.alarmId = alarm.id
            response.title = alarm.title
            response.body = alarm.body
            response.type = alarm.alarmType.getName()
        }

        private fun copyAlarmTargets(response: AlarmResponse, alarm: Alarm) {
            response.itemId = alarm.item?.id
            response.questionId = alarm.question?.id
            response.commentId = alarm.getComment()?.id
            response.followerId = alarm.sender?.id
            val itemEdit = alarm.itemEditReq
            response.itemEditReqId = itemEdit?.id
            if (itemEdit != null) response.itemEditType = itemEdit.itemEditReqReason.toString()
        }

    }
}
