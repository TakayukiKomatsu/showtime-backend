package org.example.showtimebackend.show.service;

import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.studio.entity.StudioEntity;
import org.example.showtimebackend.studio.service.StudioService;
import org.example.showtimebackend.show.dto.CreateShowRequest;
import org.example.showtimebackend.show.dto.ShowResponse;
import org.example.showtimebackend.show.dto.UpdateShowRequest;
import org.example.showtimebackend.show.entity.ShowEntity;
import org.example.showtimebackend.show.entity.ShowType;
import org.example.showtimebackend.show.repository.ShowRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ShowService {

    private final ShowRepository showRepository;
    private final ShowMapper showMapper;
    private final StudioService studioService;

    public ShowService(ShowRepository showRepository, ShowMapper showMapper, StudioService studioService) {
        this.showRepository = showRepository;
        this.showMapper = showMapper;
        this.studioService = studioService;
    }

    public ShowResponse create(UUID studioId, CreateShowRequest request) {
        if (showRepository.existsByTitleAndStudioId(request.title(), studioId)) {
            throw new DuplicateResourceException("Show", "title", request.title());
        }

        StudioEntity studio = studioService.getEntityById(studioId);
        ShowEntity entity = new ShowEntity(
                studio,
                request.title(),
                request.description(),
                request.type(),
                request.releaseYear()
        );

        ShowEntity saved = showRepository.save(entity);
        return showMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ShowResponse getById(UUID studioId, UUID id) {
        ShowEntity entity = showRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
        return showMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<ShowResponse> getAllByStudio(UUID studioId, Pageable pageable) {
        Page<ShowEntity> page = showRepository.findByStudioId(studioId, pageable);
        List<ShowResponse> content = page.getContent().stream()
                .map(showMapper::toResponse)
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
    public PageResponse<ShowResponse> getByStudioAndType(UUID studioId, ShowType type, Pageable pageable) {
        Page<ShowEntity> page = showRepository.findByStudioIdAndType(studioId, type, pageable);
        List<ShowResponse> content = page.getContent().stream()
                .map(showMapper::toResponse)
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

    public ShowResponse update(UUID studioId, UUID id, UpdateShowRequest request) {
        ShowEntity entity = showRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));

        if (request.title() != null && !request.title().equals(entity.getTitle())) {
            if (showRepository.existsByTitleAndStudioId(request.title(), studioId)) {
                throw new DuplicateResourceException("Show", "title", request.title());
            }
            entity.setTitle(request.title());
        }

        if (request.description() != null) {
            entity.setDescription(request.description());
        }

        if (request.type() != null) {
            entity.setType(request.type());
        }

        if (request.releaseYear() != null) {
            entity.setReleaseYear(request.releaseYear());
        }

        ShowEntity saved = showRepository.save(entity);
        return showMapper.toResponse(saved);
    }

    public void delete(UUID studioId, UUID id) {
        ShowEntity entity = showRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
        showRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public ShowEntity getEntityById(UUID id) {
        return showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
    }

    @Transactional(readOnly = true)
    public ShowEntity getEntityByIdAndStudio(UUID id, UUID studioId) {
        return showRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", id));
    }

    public void updateMetrics(UUID showId, BigDecimal averageScore, Integer totalReviews) {
        showRepository.updateShowMetrics(showId, averageScore, totalReviews);
    }

    /**
     * Add media files to a show.
     *
     * @param studioId The studio UUID
     * @param showId   The show UUID
     * @param filePaths The list of file paths to add
     * @return The complete list of media files for the show
     */
    public List<String> addMediaFiles(UUID studioId, UUID showId, List<String> filePaths) {
        ShowEntity entity = showRepository.findByIdAndStudioId(showId, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", showId));

        for (String path : filePaths) {
            entity.addMediaFile(path);
        }

        showRepository.save(entity);
        return entity.getMediaFilesList();
    }

    /**
     * Get media files for a show.
     *
     * @param studioId The studio UUID
     * @param showId   The show UUID
     * @return The list of media files for the show
     */
    @Transactional(readOnly = true)
    public List<String> getMediaFiles(UUID studioId, UUID showId) {
        ShowEntity entity = showRepository.findByIdAndStudioId(showId, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Show", "id", showId));
        return entity.getMediaFilesList();
    }
}
