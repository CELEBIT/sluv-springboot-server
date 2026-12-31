package com.sluv.api.search.engine

import org.springframework.stereotype.Service

@Service
interface SearchEngine {
    fun getSearchItemIds(keyword: String): List<Long?>
    fun getSearchQuestionIds(keyword: String): List<Long?>
    fun getSearchUserIds(keyword: String): List<Long?>
}
