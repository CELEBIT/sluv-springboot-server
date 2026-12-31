package com.sluv.api.domain.search

import com.sluv.api.search.engine.DBSearchEngine
import com.sluv.domain.item.entity.Item
import com.sluv.domain.item.repository.ItemRepository
import com.sluv.domain.question.repository.QuestionRepository
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*

class DBSearchEngineTest {
    private val items = mock(ItemRepository::class.java)
    private val questions = mock(QuestionRepository::class.java)
    private val users = mock(UserRepository::class.java)
    private val engine = DBSearchEngine(items, questions, users)

    @Test
    fun addsDenimSynonymAndPreservesDuplicates() {
        // given
        `when`(items.getSearchItemIds("청바지")).thenReturn(listOf(item(1L)))
        `when`(items.getSearchItemIds("상의")).thenReturn(listOf(item(2L)))
        `when`(items.getSearchItemIds("데님바지")).thenReturn(listOf(item(1L)))
        // when
        val result = engine.getSearchItemIds("청바지 상의")
        // then
        assertEquals(listOf(1L, 2L, 1L), result)
        verify(items).getSearchItemIds("데님바지")
    }

    @Test
    fun splitsUserSearchInKeywordOrder() {
        // given
        `when`(users.getSearchUserIds("가")).thenReturn(listOf(User.builder().id(2L).build()))
        `when`(users.getSearchUserIds("나")).thenReturn(listOf(User.builder().id(1L).build()))
        // when
        val result = engine.getSearchUserIds("가 나")
        // then
        assertEquals(listOf(2L, 1L), result)
    }

    private fun item(id: Long): Item {
        return Item.builder().id(id).build()
    }
}
