package org.example.showtimebackend.review.service;

import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ForbiddenException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.show.entity.ShowEntity;
import org.example.showtimebackend.show.service.ShowService;
import org.example.showtimebackend.user.entity.UserEntity;
import org.example.showtimebackend.user.service.UserService;
import org.example.showtimebackend.review.dto.CreateReviewRequest;
import org.example.showtimebackend.review.dto.ReviewResponse;
import org.example.showtimebackend.review.dto.UpdateReviewRequest;
import org.example.showtimebackend.review.entity.ReviewEntity;
import org.example.showtimebackend.review.repository.ReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final UserService userService;
    private final ShowService showService;

    public ReviewService(ReviewRepository reviewRepository, ReviewMapper reviewMapper,
                         UserService userService, ShowService showService) {
        this.reviewRepository = reviewRepository;
        this.reviewMapper = reviewMapper;
        this.userService = userService;
        this.showService = showService;
    }

    public ReviewResponse create(UUID userId, UUID studioId, CreateReviewRequest request) {
        UserEntity user = userService.getEntityById(userId);
        ShowEntity show = showService.getEntityByIdAndStudio(request.showId(), studioId);

        // Verify user belongs to the same studio as the show
        if (!user.getStudio().getId().equals(show.getStudio().getId())) {
            throw new ForbiddenException("User cannot review shows from a different studio");
        }

        // Check if user already reviewed this show
        if (reviewRepository.existsByUserIdAndShowId(userId, request.showId())) {
            throw new DuplicateResourceException("Review", "user and show", userId + "/" + request.showId());
        }

        ReviewEntity entity = new ReviewEntity(user, show, show.getStudio(), request.score(), request.comment());
        ReviewEntity saved = reviewRepository.save(entity);

        updateShowMetrics(show.getId());

        return reviewMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getById(UUID id, UUID studioId) {
        ReviewEntity entity = reviewRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        return reviewMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getByShow(UUID showId, Pageable pageable) {
        Page<ReviewEntity> page = reviewRepository.findByShowId(showId, pageable);
        List<ReviewResponse> content = page.getContent().stream()
                .map(reviewMapper::toResponse)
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
    public PageResponse<ReviewResponse> getByUser(UUID userId, Pageable pageable) {
        Page<ReviewEntity> page = reviewRepository.findByUserId(userId, pageable);
        List<ReviewResponse> content = page.getContent().stream()
                .map(reviewMapper::toResponse)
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

    public ReviewResponse update(UUID id, UUID userId, UpdateReviewRequest request) {
        ReviewEntity entity = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        // Only the review owner can update
        if (!entity.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only update your own reviews");
        }

        if (request.score() != null) {
            entity.setScore(request.score());
        }

        if (request.comment() != null) {
            entity.setComment(request.comment());
        }

        ReviewEntity saved = reviewRepository.save(entity);

        updateShowMetrics(entity.getShow().getId());

        return reviewMapper.toResponse(saved);
    }

    public void delete(UUID id, UUID userId, boolean isAdmin) {
        ReviewEntity entity = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        // Only review owner or admin can delete
        if (!isAdmin && !entity.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only delete your own reviews");
        }

        UUID showId = entity.getShow().getId();
        reviewRepository.delete(entity);

        updateShowMetrics(showId);
    }

    private void updateShowMetrics(UUID showId) {
        BigDecimal avgScore = reviewRepository.calculateAverageScoreByShowId(showId);
        Integer totalReviews = reviewRepository.countByShowId(showId);

        if (avgScore == null) {
            avgScore = BigDecimal.ZERO;
        } else {
            avgScore = avgScore.setScale(2, RoundingMode.HALF_UP);
        }

        showService.updateMetrics(showId, avgScore, totalReviews);
    }
}
