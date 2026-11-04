package com.example.thymeleaftutorial4.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ImageStorageService {

    // ADDED: Images are stored outside PostgreSQL.
    private final Path rootDirectory =
            Paths.get("uploads").toAbsolutePath().normalize();

    // ADDED: Only these image extensions are accepted.
    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "gif");

    // ADDED: Maximum permitted image size: 5 MB.
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    public String store(MultipartFile file, String category) {

        // No image supplied: nothing to store.
        if (file == null || file.isEmpty()) {
            return null;
        }

        try {

            // STEP 1: Reject oversized uploads.
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                        "Image must not exceed 5 MB."
                );
            }

            // STEP 2: Obtain the original extension.
            String originalFilename = file.getOriginalFilename();

            if (originalFilename == null
                    || !originalFilename.contains(".")) {

                throw new IllegalArgumentException(
                        "The uploaded file must have an image extension."
                );
            }
//I REACHED HERE
            String extension = originalFilename
                    .substring(originalFilename.lastIndexOf('.') + 1)
                    .toLowerCase(Locale.ROOT);

            // STEP 3: Validate the extension.
            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                throw new IllegalArgumentException(
                        "Only JPG, JPEG, PNG, and GIF images are allowed."
                );
            }

            // STEP 4: Validate the supplied media type.
            String contentType = file.getContentType();

            if (contentType == null
                    || !contentType.toLowerCase(Locale.ROOT)
                    .startsWith("image/")) {

                throw new IllegalArgumentException(
                        "The uploaded file must be an image."
                );
            }

            // STEP 5: Check that the content can actually be decoded as an image.
            // Do not rely only on the filename or browser-supplied content type.
            try (InputStream inputStream = file.getInputStream()) {

                BufferedImage image = ImageIO.read(inputStream);

                if (image == null) {
                    throw new IllegalArgumentException(
                            "The uploaded file is not a valid supported image."
                    );
                }
            }

            // STEP 6: Create a unique filename.
            // The user's original filename is never used as the saved filename.
            String uniqueFilename =
                    UUID.randomUUID() + "." + extension;

            // STEP 7: Keep different categories in separate folders.
            Path categoryDirectory = rootDirectory.resolve(category)
                    .normalize();

            // Ensure the resolved directory remains inside the root directory.
            if (!categoryDirectory.startsWith(rootDirectory)) {
                throw new IllegalArgumentException(
                        "Invalid image storage category."
                );
            }

            Files.createDirectories(categoryDirectory);

            Path destination = categoryDirectory
                    .resolve(uniqueFilename)
                    .normalize();

            // ADDED: Prevent path traversal.
            if (!destination.startsWith(categoryDirectory)) {
                throw new IllegalArgumentException(
                        "Invalid image destination."
                );
            }

            // STEP 8: Save the actual image file.
            file.transferTo(destination);

            // STEP 9: Return the relative storage key for PostgreSQL.
            return category + "/" + uniqueFilename;

        } catch (IOException exception) {

            throw new RuntimeException(
                    "Failed to store the uploaded image.",
                    exception
            );
        }
    }


    // ADDED: Remove an image when it is replaced or its record is deleted.
    public void delete(String imageName) {

        if (imageName == null || imageName.isBlank()) {
            return;
        }

        try {

            Path imagePath = rootDirectory
                    .resolve(imageName)
                    .normalize();

            // Prevent deletion outside the uploads directory.
            if (!imagePath.startsWith(rootDirectory)) {
                throw new IllegalArgumentException(
                        "Invalid image path."
                );
            }

            Files.deleteIfExists(imagePath);

        } catch (IOException exception) {

            throw new RuntimeException(
                    "Failed to delete the stored image.",
                    exception
            );
        }
    }
}