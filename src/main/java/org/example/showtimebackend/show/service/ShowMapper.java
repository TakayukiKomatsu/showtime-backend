package org.example.showtimebackend.show.service;

import org.example.showtimebackend.show.dto.ShowResponse;
import org.example.showtimebackend.show.entity.ShowEntity;
import org.springframework.stereotype.Component;

@Component
public class ShowMapper {

    public ShowResponse toResponse(ShowEntity entity) {
        return new ShowResponse(
                entity.getId(),
                entity.getStudio().getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getType(),
                entity.getReleaseYear(),
                entity.getAverageScore(),
                entity.getTotalReviews(),
                entity.getMediaFilesList(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
