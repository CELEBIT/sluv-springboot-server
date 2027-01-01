package com.sluv.batch.question

import com.sluv.domain.question.entity.DailyHotQuestion
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionBuy
import com.sluv.domain.question.repository.DailyHotQuestionRepository
import com.sluv.domain.question.repository.QuestionRepository
import com.sluv.infra.alarm.service.QuestionAlarmService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.transaction.annotation.Transactional

class QuestionSchedulerTest {
    private val daily = mock<DailyHotQuestionRepository>()
    private val questions = mock<QuestionRepository>()
    private val alarms = mock<QuestionAlarmService>()
    private val scheduler = QuestionScheduler(daily, questions, alarms)

    @Test
    fun replacesDailyQuestionsInQueryOrder() {
        // given
        val first = mock<Question>()
        val second = mock<Question>()
        whenever(questions.updateDailyHotQuestion()).thenReturn(listOf(first, second))
        // when
        scheduler.updateDailyHotQuestion()
        // then
        val captured = argumentCaptor<DailyHotQuestion>()
        val order = inOrder(daily, questions)
        order.verify(daily).deleteAll()
        order.verify(questions).updateDailyHotQuestion()
        order.verify(daily, times(2)).save(captured.capture())
        assertEquals(listOf(first, second), captured.allValues.map { it.question })
    }

    @Test
    fun deletesOldDailyQuestionsWhenTheQueryIsEmpty() {
        // given
        whenever(questions.updateDailyHotQuestion()).thenReturn(emptyList())
        // when
        scheduler.updateDailyHotQuestion()
        // then
        verify(daily).deleteAll()
        verify(daily, never()).save(any<DailyHotQuestion>())
    }

    @Test
    fun stopsWhenDeletingDailyQuestionsFails() {
        // given
        val failure = IllegalStateException("delete failed")
        doThrow(failure).whenever(daily).deleteAll()
        // when
        val actual = assertThrows(IllegalStateException::class.java) { scheduler.updateDailyHotQuestion() }
        // then
        assertSame(failure, actual)
        verifyNoInteractions(questions, alarms)
    }

    @Test
    fun sendsAlarmsForExpiredVotesInQueryOrder() {
        // given
        whenever(questions.getEndTimeBetweenNow(60000)).thenReturn(listOf(vote(7L), vote(8L)))
        // when
        scheduler.checkQuestionVoteEnd()
        // then
        val order = inOrder(questions, alarms)
        order.verify(questions).getEndTimeBetweenNow(60000)
        order.verify(alarms).sendAlarmAboutQuestionVote(7L)
        order.verify(alarms).sendAlarmAboutQuestionVote(8L)
    }

    @Test
    fun doesNotSendAlarmsForAnEmptyVoteQuery() {
        // given
        whenever(questions.getEndTimeBetweenNow(60000)).thenReturn(emptyList())
        // when
        scheduler.checkQuestionVoteEnd()
        // then
        verifyNoInteractions(alarms)
    }

    @Test
    fun stopsSendingAlarmsWhenOneFails() {
        // given
        val failure = IllegalStateException("alarm failed")
        whenever(questions.getEndTimeBetweenNow(60000)).thenReturn(listOf(vote(7L), vote(8L)))
        doThrow(failure).whenever(alarms).sendAlarmAboutQuestionVote(7L)
        // when
        val actual = assertThrows(IllegalStateException::class.java) { scheduler.checkQuestionVoteEnd() }
        // then
        assertSame(failure, actual)
        verify(alarms, never()).sendAlarmAboutQuestionVote(8L)
    }

    @Test
    fun keepsDailyScheduleAndTransaction() {
        // given
        val method = QuestionScheduler::class.java.getMethod("updateDailyHotQuestion")
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals("0 0 0 * * *", schedule.cron)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }

    @Test
    fun keepsOneMinuteVoteChecksAndTransaction() {
        // given
        val method = QuestionScheduler::class.java.getMethod("checkQuestionVoteEnd")
        // when
        val schedule = method.getAnnotation(Scheduled::class.java)
        // then
        assertEquals(60000L, schedule.fixedRate)
        assertNotNull(method.getAnnotation(Transactional::class.java))
    }

    private fun vote(id: Long): QuestionBuy = QuestionBuy.builder().id(id).build()
}
