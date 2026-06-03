package com.photogram.util;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

public final class FileUploadUtil {
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png");
    private static final long MAX_SIZE = 5 * 1024 * 1024;

    private FileUploadUtil() {}

    public static String saveImage(Part part, ServletContext context, String subfolder) throws IOException {
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String contentType = part.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new IOException("Разрешены только JPEG и PNG");
        }
        if (part.getSize() > MAX_SIZE) {
            throw new IOException("Файл слишком большой (макс. 5 МБ)");
        }

        String ext = contentType.contains("png") ? ".png" : ".jpg";
        String fileName = UUID.randomUUID() + ext;

        Path uploadDir = Paths.get(context.getRealPath("/uploads"), subfolder);
        Files.createDirectories(uploadDir);
        Path target = uploadDir.resolve(fileName);
        part.write(target.toString());

        return "/uploads/" + subfolder + "/" + fileName;
    }
}
