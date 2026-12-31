package com.sluv.batch.question

import com.sluv.domain.question.entity.DailyHotQuestion
import com.sluv.domain.question.repository.DailyHotQuestionRepository
import com.sluv.domain.question.repository.QuestionRepository
import com.sluv.infra.alarm.service.QuestionAlarmService
import java.util.Calendar
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class QuestionScheduler(
    private val dailyHotQuestionRepository: DailyHotQuestionRepository,
    private val questionRepository: QuestionRepository,
    private val questionAlarmService: QuestionAlarmService
) {
    private val log = LoggerFactory.getLogger(QuestionScheduler::class.java)

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    fun updateDailyHotQuestion() {
        log.info("DailyHotQuestion Update Time: {}", Calendar.getInstance().time)
        log.info("Delete Old DailyHotQuestion Data")
        dailyHotQuestionRepository.deleteAll()

        log.info("Get DailyHotQuestion. Time: {}", Calendar.getInstance().time)
        val questions = questionRepository.updateDailyHotQuestion()

        log.info("Save DailyHotQuestion. Time: {}", Calendar.getInstance().time)
        questions.forEach { question ->
            val dailyQuestion = DailyHotQuestion.toEntity(question)
            dailyHotQuestionRepository.save(dailyQuestion)
        }
    }

    @Transactional
    @Scheduled(fixedRate = VOTE_END_CHECK_PERIOD)
    fun checkQuestionVoteEnd() {
        log.info("QuestionVoteEnd Check Time: {}", Calendar.getInstance().time)
        val expiredVotes = questionRepository.getEndTimeBetweenNow(VOTE_END_CHECK_PERIOD.toInt())
        expiredVotes.forEach { question -> println("dd: ${question.id}") }
        expiredVotes.forEach { question -> questionAlarmService.sendAlarmAboutQuestionVote(question.id) }
    }

    companion object {
        private const val VOTE_END_CHECK_PERIOD = 60_000L
    }
}
