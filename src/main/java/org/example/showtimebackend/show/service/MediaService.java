package org.example.showtimebackend.show.service;

import org.example.showtimebackend.common.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Service for handling media file uploads.
 * Validates file types, saves files to local storage, and manages file paths.
 */
@Service
public class MediaService {

    // Allowed MIME types for image uploads
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/jpg"
    );

    // Allowed file extensions
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "png", "jpg", "jpeg"
    );

    // Maximum file size: 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Validates and saves an uploaded file for a specific show.
     *
     * @param showId The UUID of the show
     * @param file   The uploaded file
     * @return The relative path to the saved file
     * @throws BadRequestException if validation fails
     * @throws IOException         if file saving fails
     */
    public String saveFile(UUID showId, MultipartFile file) throws IOException {
        // Validate file
        validateFile(file);

        // Create show-specific directory
        Path showUploadPath = Paths.get(uploadDir, showId.toString());
        Files.createDirectories(showUploadPath);

        // Generate unique filename to avoid collisions
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String newFilename = UUID.randomUUID().toString() + "." + extension;

        // Save file
        Path filePath = showUploadPath.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return relative path for storage in database
        return showId.toString() + "/" + newFilename;
    }

    /**
     * Validates the uploaded file for type and size.
     *
     * @param file The file to validate
     * @throws BadRequestException if validation fails
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }

        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("File size exceeds maximum allowed size of 10MB");
        }

        // Check content type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Invalid file type. Allowed types: PNG, JPEG, JPG");
        }

        // Check file extension
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new BadRequestException("Invalid filename");
        }

        String extension = getFileExtension(filename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BadRequestException("Invalid file extension. Allowed extensions: png, jpg, jpeg");
        }
    }

    /**
     * Extracts the file extension from a filename.
     *
     * @param filename The filename
     * @return The extension (without the dot)
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * Deletes a media file from storage.
     *
     * @param relativePath The relative path of the file to delete
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteFile(String relativePath) {
        try {
            Path filePath = Paths.get(uploadDir, relativePath);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Gets the full path to the uploads directory.
     *
     * @return The uploads directory path
     */
    public Path getUploadPath() {
        return Paths.get(uploadDir);
    }
}
