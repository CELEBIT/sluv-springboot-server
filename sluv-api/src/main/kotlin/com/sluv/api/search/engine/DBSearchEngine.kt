package com.sluv.api.search.engine

import com.sluv.api.common.collection.toUnmodifiableList
import com.sluv.domain.item.repository.ItemRepository
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.repository.QuestionRepository
import com.sluv.domain.user.repository.UserRepository
import java.util.regex.Pattern
import org.springframework.stereotype.Service

@Service
class DBSearchEngine(
    private val itemRepository: ItemRepository,
    private val questionRepository: QuestionRepository,
    private val userRepository: UserRepository
) : SearchEngine {
    override fun getSearchItemIds(keyword: String): List<Long?> {
        val keywords = splitKeywords(keyword).toMutableList()
        val result = mutableListOf<Long?>()

        if (keywords.contains("청바지")) {
            keywords.add("데님바지")
        }

        for (word in keywords) {
            val itemIds = itemRepository.getSearchItemIds(word).asSequence().map { it.id }.toUnmodifiableList()
            result.addAll(itemIds)
        }

        return result
    }

    override fun getSearchQuestionIds(keyword: String): List<Long?> {
        val keywords = splitKeywords(keyword)
        val result = mutableListOf<Long?>()

        for (word in keywords) {
            val searchQuestions = questionRepository.getSearchQuestionIds(word)
            val questionIds = searchQuestions.asSequence().map { it.id }.distinct().toUnmodifiableList()
            searchQuestions.sortWith(compareByDescending<Question> { question -> question.createdAt ?: throw NullPointerException() })
            result.addAll(questionIds)
        }

        return result
    }

    override fun getSearchUserIds(keyword: String): List<Long?> {
        val keywords = splitKeywords(keyword)
        val result = mutableListOf<Long?>()

        for (word in keywords) {
            val userIds = userRepository.getSearchUserIds(word).asSequence().map { it.id }.toUnmodifiableList()
            result.addAll(userIds)
        }

        return result
    }

    private fun splitKeywords(keyword: String): List<String> {
        return Pattern.compile(" ").split(keyword).toList()
    }
}
