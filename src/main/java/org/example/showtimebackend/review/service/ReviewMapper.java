package org.example.showtimebackend.review.service;

import org.example.showtimebackend.review.dto.ReviewResponse;
import org.example.showtimebackend.review.entity.ReviewEntity;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(ReviewEntity entity) {
        return new ReviewResponse(
                entity.getId(),
                entity.getUser().getId(),
                entity.getUser().getName(),
                entity.getShow().getId(),
                entity.getShow().getTitle(),
                entity.getStudio().getId(),
                entity.getScore(),
                entity.getComment(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
