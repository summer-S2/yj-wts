package com.yjwts.notice;

import java.time.LocalDateTime;

public record Notice(
        Long id,
        String title,
        String body,
        Long authorId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
