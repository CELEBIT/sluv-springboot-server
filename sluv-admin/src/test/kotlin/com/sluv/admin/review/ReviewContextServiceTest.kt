package com.sluv.admin.review

import com.sluv.domain.celeb.entity.InterestedCeleb
import com.sluv.domain.celeb.entity.NewCeleb
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.entity.CommentReport
import com.sluv.domain.item.entity.TempItem
import com.sluv.domain.item.enums.ItemStatus
import com.sluv.domain.question.entity.Question
import com.sluv.domain.question.entity.QuestionItem
import com.sluv.domain.question.enums.QuestionStatus
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.entity.UserReport
import com.sluv.domain.user.enums.UserStatus
import jakarta.persistence.EntityManager
import jakarta.persistence.Query
import jakarta.persistence.TypedQuery
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.startsWith
import org.mockito.Mockito.RETURNS_SELF
import org.mockito.kotlin.*
import org.springframework.web.server.ResponseStatusException

class ReviewContextServiceTest {
    private val em = mock<EntityManager>()
    private val service = ReviewContextService(em)

    @Test
    fun invalidFiltersNeverTouchDatabase() {
        // given
        // when
        val invalidKind: () -> Unit = { service.catalog("other", 1, 0, 10) }
        val invalidPage: () -> Unit = { service.catalog("celeb", 1, -1, 10) }
        val invalidSize: () -> Unit = { service.catalog("brand", 1, 0, 21) }
        // then
        assertThrows(ResponseStatusException::class.java, invalidKind)
        assertThrows(ResponseStatusException::class.java, invalidPage)
        assertThrows(ResponseStatusException::class.java, invalidSize)
        verifyNoInteractions(em)
    }

    @Test
    fun memberReportShowsProfileAndDoesNotInventPostOrigin() {
        // given
        val user = user(7, "회원")
        val report = mock<UserReport>()
        whenever(report.reported).thenReturn(user)
        whenever(em.find(UserReport::class.java, 23L)).thenReturn(report)
        // when
        val result = service.report("user", 23)
        // then
        assertEquals("PROFILE", result.content[0].type)
        assertEquals(7L, result.content[0].id)
        assertTrue(checkNotNull(result.notice).contains("저장되어 있지 않습니다"))
        assertNull(result.content[0].content)
    }

    @Test
    fun deletedMissingReportIsNotFabricated() {
        // given
        // when
        val request: () -> Unit = { service.report("item", 23) }
        // then
        assertThrows(ResponseStatusException::class.java, request)
    }

    @Test
    fun catalogPaginationContinuesIntoDraftsWithoutDroppingTotal() {
        // given
        val rows = stubDraftCatalog()
        // when
        val result = service.catalog("brand", 3, 1, 2)
        // then
        assertEquals(5L, result.totalElements)
        assertTrue(result.hasNext)
        assertEquals("DRAFT", result.content[0].type)
        verify(rows).setFirstResult(0)
        verify(rows).setMaxResults(2)
    }

    @Test
    fun commentReportIncludesQuestionAndParentComment() {
        // given
        stubCommentReport()
        // when
        val source = service.report("comment", 23).content[0]
        // then
        assertEquals(50L, source.id)
        assertEquals("부모 게시글", source.title)
        assertEquals(80L, source.highlightedCommentId)
        assertEquals("신고된 댓글", source.highlightedComment)
        assertEquals("상위 댓글", source.parentComment)
        assertEquals(1, checkNotNull(source.images).size)
    }

    @Test
    fun interestOnlyRequestIsVisibleWithoutAnyPost() {
        // given
        stubInterestCatalog()
        // when
        val result = service.catalog("celeb", 21, 0, 10)
        // then
        assertEquals(1L, result.totalElements)
        assertFalse(result.hasNext)
        assertEquals("INTEREST", result.content[0].type)
        assertEquals(7L, result.content[0].authorId)
        assertEquals("구분 기록 없음", checkNotNull(result.content[0].metadata)["선택 경로"])
        assertTrue(checkNotNull(result.content[0].images).isEmpty())
    }

    private fun user(id: Long, name: String): User {
        val user = mock<User>()
        whenever(user.id).thenReturn(id)
        whenever(user.nickname).thenReturn(name)
        whenever(user.userStatus).thenReturn(UserStatus.ACTIVE)
        return user
    }

    private fun count(value: Long): TypedQuery<Long> {
        val query = mock<TypedQuery<Long>>(defaultAnswer = RETURNS_SELF)
        whenever(query.singleResult).thenReturn(value)
        return query
    }

    private fun stubDraftCatalog(): Query {
        val itemCount = count(2)
        val draftCount = count(3)
        whenever(em.createQuery("select count(s) from Item s where s.newBrand.id = :id", Long::class.javaObjectType))
            .thenReturn(itemCount)
        whenever(em.createQuery("select count(s) from TempItem s where s.newBrand.id = :id", Long::class.javaObjectType))
            .thenReturn(draftCount)
        val rows = mock<Query>(defaultAnswer = RETURNS_SELF)
        val draft = draft()
        whenever(rows.resultList).thenReturn(listOf(draft))
        val query = "select s from TempItem s where s.newBrand.id = :id order by s.createdAt desc, s.id desc"
        whenever(em.createQuery(query)).thenReturn(rows)
        val images = mock<TypedQuery<String>>(defaultAnswer = RETURNS_SELF)
        whenever(images.resultList).thenReturn(emptyList())
        whenever(em.createQuery(startsWith("select i.tempItemImgUrl"), eq(String::class.java))).thenReturn(images)
        return rows
    }

    private fun draft(): TempItem {
        val author = user(8, "작성자")
        val draft = mock<TempItem>()
        whenever(draft.id).thenReturn(31L)
        whenever(draft.user).thenReturn(author)
        whenever(draft.itemStatus).thenReturn(ItemStatus.ACTIVE)
        whenever(draft.name).thenReturn("임시 글")
        return draft
    }

    private fun stubCommentReport() {
        val author = user(7, "작성자")
        val question = question(author)
        val comment = reportedComment(author, question)
        val report = mock<CommentReport>()
        whenever(report.comment).thenReturn(comment)
        whenever(em.find(CommentReport::class.java, 23L)).thenReturn(report)
        val images = mock<TypedQuery<String>>(defaultAnswer = RETURNS_SELF)
        whenever(images.resultList).thenReturn(listOf("https://example.com/image.png"))
        whenever(em.createQuery(startsWith("select i.imgUrl"), eq(String::class.java))).thenReturn(images)
        val linked = mock<TypedQuery<QuestionItem>>(defaultAnswer = RETURNS_SELF)
        whenever(linked.resultList).thenReturn(emptyList())
        whenever(em.createQuery(startsWith("select i from QuestionItem"), eq(QuestionItem::class.java))).thenReturn(linked)
    }

    private fun question(author: User): Question {
        val question = mock<Question>()
        whenever(question.id).thenReturn(50L)
        whenever(question.title).thenReturn("부모 게시글")
        whenever(question.user).thenReturn(author)
        whenever(question.questionStatus).thenReturn(QuestionStatus.ACTIVE)
        return question
    }

    private fun reportedComment(author: User, question: Question): Comment {
        val parent = mock<Comment>()
        whenever(parent.content).thenReturn("상위 댓글")
        val comment = mock<Comment>()
        whenever(comment.id).thenReturn(80L)
        whenever(comment.content).thenReturn("신고된 댓글")
        whenever(comment.question).thenReturn(question)
        whenever(comment.parent).thenReturn(parent)
        whenever(comment.user).thenReturn(author)
        return comment
    }

    private fun stubInterestCatalog() {
        val zero = count(0)
        val one = count(1)
        whenever(em.createQuery(startsWith("select count(s)"), eq(Long::class.javaObjectType))).thenAnswer {
            when (it.getArgument<String>(0).contains("InterestedCeleb")) {
                true -> one
                false -> zero
            }
        }
        val celeb = NewCeleb.builder().id(21L).celebName("뉴셀럽").build()
        val interest = InterestedCeleb.builder().id(401L).user(user(7, "선택회원")).newCeleb(celeb).build()
        val rows = mock<Query>(defaultAnswer = RETURNS_SELF)
        whenever(rows.resultList).thenReturn(listOf(interest))
        val query = "select s from InterestedCeleb s where s.newCeleb.id = :id order by s.createdAt desc, s.id desc"
        whenever(em.createQuery(query)).thenReturn(rows)
    }
}
