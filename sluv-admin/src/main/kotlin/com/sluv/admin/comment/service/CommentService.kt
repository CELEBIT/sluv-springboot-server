package com.sluv.admin.comment.service

import com.sluv.admin.comment.dto.response.CommentBlockCountResponse
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.service.CommentDomainService
import java.time.LocalDateTime
import org.springframework.stereotype.Service

@Service
class CommentService(
    private val commentDomainService: CommentDomainService
) {
    fun getCommentBlockCount(): CommentBlockCountResponse {
        val now = LocalDateTime.now()
        val records = commentDomainService.getAllBlockComment()
        val recentCount = records.count { it.createdAt.isAfter(now.minusMonths(1)) }.toLong()
        val graph = countGraph(now, records)
        return CommentBlockCountResponse.of(records.size.toLong(), recentCount, graph)
    }

    private fun countGraph(now: LocalDateTime, records: List<Comment>): List<Long> =
        (10 downTo 1).mapTo(mutableListOf()) { week ->
            val start = now.minusWeeks(week.toLong())
            val end = now.minusWeeks((week - 1).toLong())
            records.count { it.createdAt.isAfter(start) && it.createdAt.isBefore(end) }.toLong()
        }
}
