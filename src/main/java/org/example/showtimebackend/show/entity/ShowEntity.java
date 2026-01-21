package org.example.showtimebackend.show.entity;

import jakarta.persistence.*;
import org.example.showtimebackend.studio.entity.StudioEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "shows")
public class ShowEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "studio_id", nullable = false)
    private StudioEntity studio;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShowType type;

    @Column(name = "release_year")
    private Integer releaseYear;

    @Column(name = "average_score", precision = 3, scale = 2)
    private BigDecimal averageScore = BigDecimal.ZERO;

    @Column(name = "total_reviews")
    private Integer totalReviews = 0;

    // Stores comma-separated list of media file paths
    @Column(name = "media_files", columnDefinition = "TEXT")
    private String mediaFiles;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ShowEntity() {
    }

    public ShowEntity(StudioEntity studio, String title, String description, ShowType type, Integer releaseYear) {
        this.studio = studio;
        this.title = title;
        this.description = description;
        this.type = type;
        this.releaseYear = releaseYear;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public StudioEntity getStudio() {
        return studio;
    }

    public void setStudio(StudioEntity studio) {
        this.studio = studio;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ShowType getType() {
        return type;
    }

    public void setType(ShowType type) {
        this.type = type;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public BigDecimal getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(BigDecimal averageScore) {
        this.averageScore = averageScore;
    }

    public Integer getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Integer totalReviews) {
        this.totalReviews = totalReviews;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper methods for mediaFiles as List
    public List<String> getMediaFilesList() {
        if (mediaFiles == null || mediaFiles.isBlank()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(mediaFiles.split(",")));
    }

    public void setMediaFilesList(List<String> files) {
        if (files == null || files.isEmpty()) {
            this.mediaFiles = null;
        } else {
            this.mediaFiles = String.join(",", files);
        }
    }

    public void addMediaFile(String filePath) {
        List<String> files = getMediaFilesList();
        files.add(filePath);
        setMediaFilesList(files);
    }

    public String getMediaFiles() {
        return mediaFiles;
    }

    public void setMediaFiles(String mediaFiles) {
        this.mediaFiles = mediaFiles;
    }
}
