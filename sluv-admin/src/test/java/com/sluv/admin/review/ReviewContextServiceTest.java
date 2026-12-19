package com.sluv.admin.review;

import com.sluv.domain.item.entity.*;
import com.sluv.domain.item.enums.ItemStatus;
import com.sluv.domain.question.entity.*;
import com.sluv.domain.question.enums.QuestionStatus;
import com.sluv.domain.comment.entity.*;
import com.sluv.domain.user.entity.*;
import com.sluv.domain.user.enums.UserStatus;
import jakarta.persistence.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ReviewContextServiceTest {
    final EntityManager em=mock(EntityManager.class);
    final ReviewContextService service=new ReviewContextService(em);
    @Test void invalidFiltersNeverTouchDatabase() {
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.catalog("other",1,0,10));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.catalog("celeb",1,-1,10));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.catalog("brand",1,0,21));
        verifyNoInteractions(em);
    }
    @Test void memberReportShowsProfileAndDoesNotInventPostOrigin() {
        User user=mock(User.class); when(user.getId()).thenReturn(7L);when(user.getNickname()).thenReturn("회원");when(user.getUserStatus()).thenReturn(UserStatus.ACTIVE);
        UserReport report=mock(UserReport.class);when(report.getReported()).thenReturn(user);when(em.find(UserReport.class,23L)).thenReturn(report);
        var result=service.report("user",23);
        assertEquals("PROFILE",result.content().get(0).type());assertEquals(7L,result.content().get(0).id());assertTrue(result.notice().contains("저장되어 있지 않습니다"));
        assertNull(result.content().get(0).content());
    }
    @Test void deletedMissingReportIsNotFabricated() {
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.report("item",23));
    }
    @Test @SuppressWarnings("unchecked") void catalogPaginationContinuesIntoDraftsWithoutDroppingTotal() {
        TypedQuery<Long> items=mock(TypedQuery.class,RETURNS_SELF);when(items.getSingleResult()).thenReturn(2L);
        TypedQuery<Long> drafts=mock(TypedQuery.class,RETURNS_SELF);when(drafts.getSingleResult()).thenReturn(3L);
        when(em.createQuery("select count(s) from Item s where s.newBrand.id = :id",Long.class)).thenReturn(items);
        when(em.createQuery("select count(s) from TempItem s where s.newBrand.id = :id",Long.class)).thenReturn(drafts);
        Query rows=mock(Query.class,RETURNS_SELF);when(em.createQuery("select s from TempItem s where s.newBrand.id = :id order by s.createdAt desc, s.id desc")).thenReturn(rows);
        User author=mock(User.class);when(author.getId()).thenReturn(8L);when(author.getNickname()).thenReturn("작성자");
        TempItem draft=mock(TempItem.class);when(draft.getId()).thenReturn(31L);when(draft.getUser()).thenReturn(author);when(draft.getItemStatus()).thenReturn(ItemStatus.ACTIVE);when(draft.getName()).thenReturn("임시 글");
        when(rows.getResultList()).thenReturn(List.of(draft));
        TypedQuery<String> images=mock(TypedQuery.class,RETURNS_SELF);when(images.getResultList()).thenReturn(List.of());
        when(em.createQuery(startsWith("select i.tempItemImgUrl"),eq(String.class))).thenReturn(images);
        var result=service.catalog("brand",3,1,2);
        assertEquals(5,result.totalElements());assertTrue(result.hasNext());assertEquals("DRAFT",result.content().get(0).type());
        verify(rows).setFirstResult(0);verify(rows).setMaxResults(2);
    }
    @Test @SuppressWarnings("unchecked") void commentReportIncludesQuestionAndParentComment() {
        User author=mock(User.class);when(author.getId()).thenReturn(7L);when(author.getNickname()).thenReturn("작성자");
        Question question=mock(Question.class);when(question.getId()).thenReturn(50L);when(question.getTitle()).thenReturn("부모 게시글");when(question.getUser()).thenReturn(author);when(question.getQuestionStatus()).thenReturn(QuestionStatus.ACTIVE);
        Comment parent=mock(Comment.class);when(parent.getContent()).thenReturn("상위 댓글");
        Comment comment=mock(Comment.class);when(comment.getId()).thenReturn(80L);when(comment.getContent()).thenReturn("신고된 댓글");when(comment.getQuestion()).thenReturn(question);when(comment.getParent()).thenReturn(parent);when(comment.getUser()).thenReturn(author);
        CommentReport report=mock(CommentReport.class);when(report.getComment()).thenReturn(comment);when(em.find(CommentReport.class,23L)).thenReturn(report);
        TypedQuery<String> images=mock(TypedQuery.class,RETURNS_SELF);when(images.getResultList()).thenReturn(List.of("https://example.com/image.png"));
        when(em.createQuery(startsWith("select i.imgUrl"),eq(String.class))).thenReturn(images);
        TypedQuery<QuestionItem> linked=mock(TypedQuery.class,RETURNS_SELF);when(linked.getResultList()).thenReturn(List.of());when(em.createQuery(startsWith("select i from QuestionItem"),eq(QuestionItem.class))).thenReturn(linked);
        var source=service.report("comment",23).content().get(0);
        assertEquals(50L,source.id());assertEquals("부모 게시글",source.title());assertEquals(80L,source.highlightedCommentId());assertEquals("신고된 댓글",source.highlightedComment());assertEquals("상위 댓글",source.parentComment());assertEquals(1,source.images().size());
    }
    @Test @SuppressWarnings("unchecked") void interestOnlyRequestIsVisibleWithoutAnyPost() {
        TypedQuery<Long> zero=mock(TypedQuery.class,RETURNS_SELF);when(zero.getSingleResult()).thenReturn(0L);
        TypedQuery<Long> one=mock(TypedQuery.class,RETURNS_SELF);when(one.getSingleResult()).thenReturn(1L);
        when(em.createQuery(startsWith("select count(s)"),eq(Long.class))).thenAnswer(invocation -> invocation.getArgument(0,String.class).contains("InterestedCeleb") ? one : zero);
        User user=mock(User.class);when(user.getId()).thenReturn(7L);when(user.getNickname()).thenReturn("선택회원");when(user.getUserStatus()).thenReturn(UserStatus.ACTIVE);
        var celeb=com.sluv.domain.celeb.entity.NewCeleb.builder().id(21L).celebName("뉴셀럽").build();
        var interest=com.sluv.domain.celeb.entity.InterestedCeleb.builder().id(401L).user(user).newCeleb(celeb).build();
        Query rows=mock(Query.class,RETURNS_SELF);when(rows.getResultList()).thenReturn(List.of(interest));
        when(em.createQuery("select s from InterestedCeleb s where s.newCeleb.id = :id order by s.createdAt desc, s.id desc")).thenReturn(rows);
        var result=service.catalog("celeb",21,0,10);
        assertEquals(1,result.totalElements());assertFalse(result.hasNext());assertEquals("INTEREST",result.content().get(0).type());
        assertEquals(7L,result.content().get(0).authorId());assertEquals("구분 기록 없음",result.content().get(0).metadata().get("선택 경로"));
        assertTrue(result.content().get(0).images().isEmpty());
    }
}
