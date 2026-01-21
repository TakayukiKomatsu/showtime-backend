package org.example.showtimebackend.favorite.service;

import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ForbiddenException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.show.entity.ShowEntity;
import org.example.showtimebackend.show.service.ShowService;
import org.example.showtimebackend.user.entity.UserEntity;
import org.example.showtimebackend.user.service.UserService;
import org.example.showtimebackend.favorite.dto.CreateFavoriteRequest;
import org.example.showtimebackend.favorite.dto.FavoriteResponse;
import org.example.showtimebackend.favorite.entity.FavoriteEntity;
import org.example.showtimebackend.favorite.repository.FavoriteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final FavoriteMapper favoriteMapper;
    private final UserService userService;
    private final ShowService showService;

    public FavoriteService(FavoriteRepository favoriteRepository, FavoriteMapper favoriteMapper,
                           UserService userService, ShowService showService) {
        this.favoriteRepository = favoriteRepository;
        this.favoriteMapper = favoriteMapper;
        this.userService = userService;
        this.showService = showService;
    }

    public FavoriteResponse create(UUID userId, UUID studioId, CreateFavoriteRequest request) {
        UserEntity user = userService.getEntityById(userId);
        ShowEntity show = showService.getEntityByIdAndStudio(request.showId(), studioId);

        // Verify user belongs to the same studio as the show
        if (!user.getStudio().getId().equals(show.getStudio().getId())) {
            throw new ForbiddenException("User cannot favorite shows from a different studio");
        }

        // Check if already favorited
        if (favoriteRepository.existsByUserIdAndShowId(userId, request.showId())) {
            throw new DuplicateResourceException("Favorite", "user and show", userId + "/" + request.showId());
        }

        FavoriteEntity entity = new FavoriteEntity(user, show, show.getStudio());
        FavoriteEntity saved = favoriteRepository.save(entity);

        return favoriteMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FavoriteResponse getById(UUID id, UUID studioId) {
        FavoriteEntity entity = favoriteRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite", "id", id));
        return favoriteMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<FavoriteResponse> getByUser(UUID userId, Pageable pageable) {
        Page<FavoriteEntity> page = favoriteRepository.findByUserId(userId, pageable);
        List<FavoriteResponse> content = page.getContent().stream()
                .map(favoriteMapper::toResponse)
                .toList();

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    @Transactional(readOnly = true)
    public boolean isFavorited(UUID userId, UUID showId) {
        return favoriteRepository.existsByUserIdAndShowId(userId, showId);
    }

    public void delete(UUID id, UUID userId) {
        FavoriteEntity entity = favoriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite", "id", id));

        // Only the favorite owner can delete
        if (!entity.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only delete your own favorites");
        }

        favoriteRepository.delete(entity);
    }

    public void deleteByShow(UUID userId, UUID showId) {
        if (!favoriteRepository.existsByUserIdAndShowId(userId, showId)) {
            throw new ResourceNotFoundException("Favorite", "show", showId);
        }
        favoriteRepository.deleteByUserIdAndShowId(userId, showId);
    }
}
