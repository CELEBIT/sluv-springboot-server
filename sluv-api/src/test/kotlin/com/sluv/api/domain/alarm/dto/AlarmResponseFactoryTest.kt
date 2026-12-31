package com.sluv.api.domain.alarm.dto

import com.sluv.api.alarm.dto.response.AlarmResponse
import com.sluv.domain.alarm.dto.AlarmImages
import com.sluv.domain.alarm.entity.Alarm
import com.sluv.domain.alarm.enums.AlarmStatus
import com.sluv.domain.alarm.enums.AlarmType
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.entity.ItemEditReq
import com.sluv.domain.item.enums.ItemEditReqReason
import com.sluv.domain.question.entity.Question
import com.sluv.domain.user.entity.User
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AlarmResponseFactoryTest {
    @Test
    fun mapsTextAndAbsentTargets() {
        // given
        val alarm = Alarm.builder().id(7L).title("title").body("body")
            .alarmType(AlarmType.ITEM).alarmStatus(AlarmStatus.ACTIVE).build()
        val images = AlarmImages.of(emptyList(), "profile")

        // when
        val response = AlarmResponse.of(alarm, images)

        // then
        assertThat(response.alarmId).isEqualTo(7L)
        assertThat(response.title).isEqualTo("title")
        assertThat(response.body).isEqualTo("body")
        assertThat(response.type).isEqualTo("item")
        assertThat(targetIds(response)).containsExactly(null, null, null, null, null)
        assertThat(response.images).isEmpty()
        assertThat(response.userImageUrl).isEqualTo("profile")
        assertThat(response.itemEditType).isNull()
        assertThat(response.alarmStatus).isEqualTo(AlarmStatus.ACTIVE)
    }

    @Test
    fun mapsAssociatedIdsAndEditReason() {
        // given
        val alarm = alarmWithTargets()
        val images = AlarmImages.of(null, null)

        // when
        val response = AlarmResponse.of(alarm, images)

        // then
        assertThat(targetIds(response)).containsExactly(11L, 12L, 13L, 14L, 15L)
        assertThat(response.itemEditType).isEqualTo("WRONG_PRICE")
        assertThat(response.images).isNull()
        assertThat(response.userImageUrl).isNull()
    }

    private fun alarmWithTargets(): Alarm {
        val item = Item.builder().id(11L).build()
        val question = org.mockito.kotlin.mock<Question>()
        org.mockito.kotlin.whenever(question.id).thenReturn(12L)
        val comment = Comment.builder().id(13L).build()
        val sender = User.builder().id(14L).build()
        val edit = ItemEditReq.builder().id(15L)
            .itemEditReqReason(ItemEditReqReason.WRONG_PRICE).build()

        return Alarm.builder().alarmType(AlarmType.EDIT).item(item).question(question)
            .comment(comment).sender(sender).itemEditReq(edit).build()
    }

    private fun targetIds(response: AlarmResponse): List<Long?> =
        listOf(response.itemId, response.questionId, response.commentId, response.followerId, response.itemEditReqId)
}
