package com.sluv.api.domain.comment.helper

import com.sluv.api.comment.helper.CommentHelper
import com.sluv.api.item.helper.ItemHelper
import com.sluv.domain.comment.entity.Comment
import com.sluv.domain.comment.enums.CommentStatus
import com.sluv.domain.comment.repository.CommentImgRepository
import com.sluv.domain.comment.repository.CommentItemRepository
import com.sluv.domain.comment.repository.CommentLikeRepository
import com.sluv.domain.user.entity.User
import com.sluv.domain.user.repository.UserRepository
import java.time.LocalDateTime
import java.util.Optional
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.test.util.ReflectionTestUtils

@ExtendWith(MockitoExtension::class)
class CommentHelperBehaviorTest {
    @InjectMocks
    lateinit var helper: CommentHelper

    @Mock
    lateinit var commentImgRepository: CommentImgRepository

    @Mock
    lateinit var commentItemRepository: CommentItemRepository

    @Mock
    lateinit var commentLikeRepository: CommentLikeRepository

    @Mock
    lateinit var userRepository: UserRepository

    @Mock
    lateinit var itemHelper: ItemHelper

    private val author = User.builder().id(1L).nickname("author").build()
    private val comment = Comment.builder().id(7L).user(author).content("body")
        .commentStatus(CommentStatus.ACTIVE).build()

    @Test
    fun mapsEmptyAnonymousPageWithoutQueries() {
        // given
        val comments = emptyList<Comment>()

        // when
        val result = helper.getCommentResDtos(null, comments)

        // then
        assertThat(result).isEmpty()
        verifyNoInteractions(commentImgRepository, commentItemRepository, commentLikeRepository, userRepository, itemHelper)
    }

    @Test
    fun mapsAnonymousCommentAndMissingWriter() {
        // given
        prepareInputs(Optional.empty())

        // when
        val result = helper.getCommentResDtos(null, listOf(comment))[0]

        // then
        assertThat(result.id).isEqualTo(7L)
        assertThat(result.content).isEqualTo("body")
        val writer = requireNotNull(result.user)
        assertThat(writer.id).isEqualTo(-1L)
        assertThat(result.likeNum).isEqualTo(3)
        assertThat(result.likeStatus).isFalse()
        assertThat(result.hasMine).isFalse()
        assertThat(result.modifyStatus).isFalse()
        verifyReadOrder(null)
        verifyNoInteractions(itemHelper)
    }

    @Test
    fun mapsMemberLikeAndOwnership() {
        // given
        prepareInputs(Optional.of(author))
        whenever(commentLikeRepository.existsByUserIdAndCommentId(1L, 7L)).thenReturn(true)

        // when
        val result = helper.getCommentResDtos(author, listOf(comment))[0]

        // then
        val writer = requireNotNull(result.user)
        assertThat(writer.id).isEqualTo(1L)
        assertThat(result.likeStatus).isTrue()
        assertThat(result.hasMine).isTrue()
        verifyReadOrder(1L)
    }

    private fun prepareInputs(writer: Optional<User>) {
        val time = LocalDateTime.of(2024, 1, 1, 0, 0)
        ReflectionTestUtils.setField(comment, "createdAt", time)
        ReflectionTestUtils.setField(comment, "updatedAt", time)
        whenever(commentImgRepository.findAllByCommentId(7L)).thenReturn(emptyList())
        whenever(commentItemRepository.findAllByCommentId(7L)).thenReturn(emptyList())
        whenever(commentLikeRepository.countByCommentId(7L)).thenReturn(3)
        whenever(userRepository.findById(1L)).thenReturn(writer)
    }

    private fun verifyReadOrder(viewerId: Long?) {
        val calls = inOrder(commentImgRepository, commentItemRepository, commentLikeRepository, userRepository)
        calls.verify(commentImgRepository).findAllByCommentId(7L)
        calls.verify(commentItemRepository).findAllByCommentId(7L)
        calls.verify(commentLikeRepository).countByCommentId(7L)
        if (viewerId != null) {
            calls.verify(commentLikeRepository).existsByUserIdAndCommentId(viewerId, 7L)
        }
        calls.verify(userRepository).findById(1L)
        verifyNoMoreInteractions(commentImgRepository, commentItemRepository, commentLikeRepository, userRepository)
    }
}
