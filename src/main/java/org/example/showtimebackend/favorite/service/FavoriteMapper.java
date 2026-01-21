package org.example.showtimebackend.favorite.service;

import org.example.showtimebackend.favorite.dto.FavoriteResponse;
import org.example.showtimebackend.favorite.entity.FavoriteEntity;
import org.springframework.stereotype.Component;

@Component
public class FavoriteMapper {

    public FavoriteResponse toResponse(FavoriteEntity entity) {
        return new FavoriteResponse(
                entity.getId(),
                entity.getUser().getId(),
                entity.getShow().getId(),
                entity.getShow().getTitle(),
                entity.getShow().getType(),
                entity.getShow().getAverageScore(),
                entity.getStudio().getId(),
                entity.getCreatedAt()
        );
    }
}
