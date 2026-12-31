package com.sluv.api.domain.search

import com.sluv.api.search.engine.DBSearchEngine
import com.sluv.api.search.engine.SearchEngine
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.repository.ItemRepository
import com.sluv.domain.question.repository.QuestionRepository
import com.sluv.domain.user.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*

class SearchEngineApiCompatibilityTest {
    @Test
    fun javaClientReadsItemIds() {
        // given
        val items = mock(ItemRepository::class.java)
        val engine: SearchEngine = DBSearchEngine(items, mock(QuestionRepository::class.java), mock(UserRepository::class.java))
        `when`(items.getSearchItemIds("coat")).thenReturn(listOf(Item.builder().id(9L).build()))
        // when
        val ids = engine.getSearchItemIds("coat")
        // then
        assertEquals(listOf(9L), ids)
    }
}
