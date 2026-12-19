package com.janseva.service;

import com.janseva.config.UploadProperties;
import com.janseva.exception.FileStorageException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private final UploadProperties properties;

    public FileStorageService(UploadProperties properties) {
        this.properties = properties;
        try {
            Files.createDirectories(properties.root());
            Files.createDirectories(properties.root().resolve("aadhaar"));
            Files.createDirectories(properties.root().resolve("ekyc"));
        } catch (IOException ex) {
            throw new FileStorageException("Could not create the upload directory.", ex);
        }
    }

    public String storeAadhaar(MultipartFile file) {
        return store(file, "aadhaar", split(properties.getAadhaarTypes()), setOf("pdf"));
    }

    public String storePhoto(MultipartFile file) {
        return store(file, "ekyc", split(properties.getPhotoTypes()), setOf("jpg", "jpeg", "png"));
    }

    public Resource load(String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            throw new FileStorageException("File not found.");
        }
        Path root = properties.root();
        Path resolved = root.resolve(relativePath).normalize();
        if (!resolved.startsWith(root) || !Files.isRegularFile(resolved)) {
            throw new FileStorageException("File not found.");
        }
        return new FileSystemResource(resolved);
    }

    public void deleteQuietly(String relativePath) {
        if (relativePath == null) {
            return;
        }
        try {
            Path root = properties.root();
            Path resolved = root.resolve(relativePath).normalize();
            if (resolved.startsWith(root)) {
                Files.deleteIfExists(resolved);
            }
        } catch (IOException ignored) {
            // A stale file must never block a business transaction.
        }
    }

    private String store(MultipartFile file, String directory, Set<String> allowedTypes, Set<String> allowedExtensions) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Please choose a file to upload.");
        }
        if (file.getSize() > properties.getMaxBytes()) {
            throw new FileStorageException("The file is larger than the permitted limit.");
        }

        String contentType = file.getContentType() == null
                ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!allowedTypes.contains(contentType)) {
            throw new FileStorageException("Unsupported file type. Allowed types: " + allowedTypes);
        }

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = extensionOf(original);
        if (!allowedExtensions.contains(extension)) {
            throw new FileStorageException("Unsupported file extension.");
        }
        if (!magicMatches(file, extension)) {
            throw new FileStorageException("The file content does not match its declared type.");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path targetDir = properties.root().resolve(directory).normalize();
        if (!targetDir.startsWith(properties.root())) {
            throw new FileStorageException("Invalid upload destination.");
        }

        try {
            Files.createDirectories(targetDir);
            Path target = targetDir.resolve(filename).normalize();
            if (!target.startsWith(targetDir)) {
                throw new FileStorageException("Invalid upload destination.");
            }
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new FileStorageException("The file could not be stored.", ex);
        }
        return directory + "/" + filename;
    }

    private boolean magicMatches(MultipartFile file, String extension) {
        try (InputStream input = file.getInputStream()) {
            byte[] header = new byte[8];
            int read = input.read(header);
            if (read < 4) {
                return false;
            }
            if ("pdf".equals(extension)) {
                return header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
            }
            if ("jpg".equals(extension) || "jpeg".equals(extension)) {
                return (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8
                        && (header[2] & 0xFF) == 0xFF;
            }
            if ("png".equals(extension)) {
                return (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E
                        && header[3] == 0x47 && header[4] == 0x0D && header[5] == 0x0A
                        && header[6] == 0x1A && header[7] == 0x0A;
            }
            return false;
        } catch (IOException ex) {
            return false;
        }
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private Set<String> split(String csv) {
        Set<String> values = new HashSet<String>();
        Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .forEach(value -> values.add(value.toLowerCase(Locale.ROOT)));
        return values;
    }

    private Set<String> setOf(String... values) {
        return new HashSet<String>(Arrays.asList(values));
    }
}
