package com.sluv.api.question.service

import com.sluv.api.question.dto.response.QuestionImgResDto
import com.sluv.api.question.dto.response.QuestionItemResDto
import com.sluv.api.question.dto.response.QuestionVoteDataDto
import com.sluv.api.question.dto.request.QuestionVoteReqDto
import com.sluv.api.question.service.QuestionVoteService
import com.sluv.domain.question.entity.QuestionVote
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.question.service.QuestionVoteDomainService
import com.sluv.domain.user.service.UserDomainService
import java.lang.Math
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionVoteService(
    private val questionDomainService: QuestionDomainService,
    private val questionVoteDomainService: QuestionVoteDomainService,
    private val userDomainService: UserDomainService
) {

    @Transactional
    fun postQuestionVote(userId: Long?, questionId: Long?, dto: QuestionVoteReqDto) {
        val user = userDomainService.findById(userId)
        log.info("질문 게시글 투표 - 사용자 : {}, 질문 게시글 : {}, 투표 : {}", user.id, questionId, dto.voteSortOrder)
        val vote = questionVoteDomainService.findByQuestionIdAndUserIdOrNull(questionId, user.id)
        if (vote != null) {
            questionVoteDomainService.deleteById(vote.id)
            return
        }

        val question = questionDomainService.findById(questionId)
        questionVoteDomainService.saveQuestionVote(question, user, dto.voteSortOrder)
    }

    @Transactional(readOnly = true)
    fun getVoteData(questionId: Long?, sortOrder: Long?): QuestionVoteDataDto? {
        val questionVotes = questionVoteDomainService.findAllByQuestionId(questionId)

        val voteNum = questionVotes.asSequence()
            .filter { questionVote: QuestionVote -> questionVote.voteSortOrder == sortOrder }
            .count().toLong()

        return QuestionVoteDataDto.of(
            voteNum,
            when {
                questionVotes.isEmpty() -> 0.0
                else -> getVotePercent(voteNum, questionVotes.size.toLong())
            }
        )
    }

    fun getTotalVoteCount(questionImages: List<QuestionImgResDto>, questionItems: List<QuestionItemResDto>): Long? {
        val imageVoteCount = questionImages.asSequence()
            .map { obj: QuestionImgResDto -> obj.voteNum ?: throw NullPointerException() }
            .sum()
        val itemVoteCount = questionItems.asSequence()
            .map { obj: QuestionItemResDto -> obj.voteNum ?: throw NullPointerException() }
            .sum()
        return imageVoteCount + itemVoteCount
    }

    private fun getVotePercent(voteNum: Long, totalVoteNum: Long): Double {
        val div = voteNum.toDouble() / totalVoteNum.toDouble()
        return Math.round(div * 1000) / 10.0
    }

    companion object {
        private val log: Logger =
            LoggerFactory.getLogger(QuestionVoteService::class.java)

    }
}
