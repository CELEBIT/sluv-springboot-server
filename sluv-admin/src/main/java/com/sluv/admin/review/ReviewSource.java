package com.sluv.admin.review;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ReviewSource(String type, Long id, String title, String content, Long authorId,
                           String authorName, String status, LocalDateTime createdAt,
                           List<String> images, Map<String, String> metadata,
                           List<SourceLink> links, Long highlightedCommentId, String highlightedComment,
                           String commentAuthor, String parentComment) {
    public record SourceLink(String label, String url) {}
    public ReviewSource(String type, Long id, String title, String content, Long authorId,
                        String authorName, String status, LocalDateTime createdAt,
                        List<String> images, Map<String, String> metadata, List<SourceLink> links) {
        this(type, id, title, content, authorId, authorName, status, createdAt, images, metadata, links, null, null, null, null);
    }
}
