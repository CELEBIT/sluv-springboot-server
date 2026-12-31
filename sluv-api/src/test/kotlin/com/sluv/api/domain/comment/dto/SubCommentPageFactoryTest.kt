package com.sluv.api.domain.comment.dto

import com.sluv.api.comment.dto.response.CommentResponse
import com.sluv.api.comment.dto.response.SubCommentPageResponse
import com.sluv.domain.comment.entity.Comment
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

class SubCommentPageFactoryTest {
    @Test fun keepsPagingAndReplyCountWithMappedContent() {
        // given
        val page = PageImpl(listOf(Comment.builder().id(7L).build()), PageRequest.of(1, 1), 4)
        val mapped = CommentResponse()
        // when
        val result = SubCommentPageResponse.of(page, listOf(mapped), 2L)
        // then
        assertThat(result.hasNext).isTrue()
        assertThat(result.page).isEqualTo(1)
        assertThat(result.content).containsExactly(mapped)
        assertThat(result.restCommentNum).isEqualTo(2L)
    }

    @Test fun keepsEmptyFinalPageAndZeroReplyCount() {
        // given
        val page = PageImpl<Comment>(emptyList(), PageRequest.of(0, 10), 0)
        // when
        val result = SubCommentPageResponse.of(page, emptyList(), 0L)
        // then
        assertThat(result.hasNext).isFalse()
        assertThat(result.page).isZero()
        assertThat(result.content).isEmpty()
        assertThat(result.restCommentNum).isZero()
    }
}
