package com.sluv.api.domain.comment.service

import com.sluv.api.comment.dto.request.CommentPostRequest
import com.sluv.api.comment.helper.*
import com.sluv.api.comment.service.CommentService
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.service.*
import com.sluv.domain.question.service.QuestionDomainService
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.exception.UserNotMatchedException
import com.sluv.domain.user.service.*
import com.sluv.infra.ai.AiModelService
import com.sluv.infra.alarm.service.CommentAlarmService
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*

@ExtendWith(MockitoExtension::class)
class CommentServiceBehaviorTest {
    @InjectMocks lateinit var service: CommentService
    @Mock lateinit var questionDomainService: QuestionDomainService
    @Mock lateinit var commentDomainService: CommentDomainService
    @Mock lateinit var commentLikeDomainService: CommentLikeDomainService
    @Mock lateinit var userDomainService: UserDomainService
    @Mock lateinit var userBlockDomainService: UserBlockDomainService
    @Mock lateinit var aiModelService: AiModelService
    @Mock lateinit var commentHelper: CommentHelper
    @Mock lateinit var commentItemHelper: CommentItemHelper
    @Mock lateinit var commentImgHelper: CommentImgHelper
    @Mock lateinit var commentAlarmService: CommentAlarmService
    private val author = User.builder().id(1L).build()
    private val comment = Comment.builder().id(7L).user(author).content("body").build()

    @Test fun createsLikeBeforeSendingAlarm() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(author)
        whenever(commentLikeDomainService.existsByUserIdAndCommentId(1L, 7L)).thenReturn(false)
        whenever(commentDomainService.findById(7L)).thenReturn(comment)
        // when
        service.postCommentLike(1L, 7L)
        // then
        val calls = inOrder(commentDomainService, commentLikeDomainService, commentAlarmService)
        calls.verify(commentLikeDomainService).existsByUserIdAndCommentId(1L, 7L)
        calls.verify(commentDomainService).findById(7L)
        calls.verify(commentLikeDomainService).saveCommentLike(author, comment)
        calls.verify(commentAlarmService).sendAlarmAboutCommentLike(1L, 7L)
        calls.verifyNoMoreInteractions()
    }

    @Test fun removesExistingLikeWithoutLoadingCommentOrSendingAlarm() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(author)
        whenever(commentLikeDomainService.existsByUserIdAndCommentId(1L, 7L)).thenReturn(true)
        // when
        service.postCommentLike(1L, 7L)
        // then
        verify(commentLikeDomainService).deleteByUserIdAndCommentId(1L, 7L)
        verify(commentLikeDomainService, never()).saveCommentLike(any(), any())
        verifyNoInteractions(commentDomainService, commentAlarmService)
    }

    @Test fun rejectsForeignUpdateBeforeChangingContentOrRelatedData() {
        // given
        prepareForeignComment()
        val request = CommentPostRequest()
        // when
        val failure = catchThrowable { service.putComment(2L, 7L, request) }
        // then
        assertThat(failure).isInstanceOf(UserNotMatchedException::class.java)
        assertThat(comment.content).isEqualTo("body")
        verifyNoInteractions(commentItemHelper, commentImgHelper, aiModelService)
    }

    @Test fun rejectsForeignDeleteBeforeDeletingAnyComments() {
        // given
        prepareForeignComment()
        // when
        val failure = catchThrowable { service.deleteComment(2L, 7L) }
        // then
        assertThat(failure).isInstanceOf(UserNotMatchedException::class.java)
        verify(commentDomainService, never()).deleteById(anyOrNull())
        verify(commentDomainService, never()).deleteAllByParentId(anyOrNull())
    }

    @Test fun deletesOwnCommentBeforeItsReplies() {
        // given
        whenever(userDomainService.findById(1L)).thenReturn(author)
        whenever(commentDomainService.findById(7L)).thenReturn(comment)
        // when
        service.deleteComment(1L, 7L)
        // then
        val calls = inOrder(commentDomainService)
        calls.verify(commentDomainService).findById(7L)
        calls.verify(commentDomainService).deleteById(7L)
        calls.verify(commentDomainService).deleteAllByParentId(7L)
        calls.verifyNoMoreInteractions()
    }

    private fun prepareForeignComment() {
        val viewer = User.builder().id(2L).build()
        whenever(userDomainService.findById(2L)).thenReturn(viewer)
        whenever(commentDomainService.findById(7L)).thenReturn(comment)
    }
}
