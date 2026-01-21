package org.example.showtimebackend.show.dto;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for media upload operations.
 */
public record MediaUploadResponse(
        UUID showId,
        String message,
        List<String> uploadedFiles,
        List<String> allMediaFiles
) {
    public static MediaUploadResponse success(UUID showId, List<String> uploadedFiles, List<String> allMediaFiles) {
        return new MediaUploadResponse(
                showId,
                "Files uploaded successfully",
                uploadedFiles,
                allMediaFiles
        );
    }

    public static MediaUploadResponse singleSuccess(UUID showId, String uploadedFile, List<String> allMediaFiles) {
        return new MediaUploadResponse(
                showId,
                "File uploaded successfully",
                List.of(uploadedFile),
                allMediaFiles
        );
    }
}
