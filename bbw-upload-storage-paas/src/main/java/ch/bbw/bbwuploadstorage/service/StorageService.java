package ch.bbw.bbwuploadstorage.service;

import ch.bbw.bbwuploadstorage.config.StorageProperties;
import ch.bbw.bbwuploadstorage.model.FileInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * Verwaltet Dateien auf dem lokalen Filesystem.
 * Pro API-Key wird ein eigenes Unterverzeichnis verwendet, sodass die
 * Daten zwischen den Keys isoliert sind: {baseDir}/{apiKey}/{album}/{file}
 */
@Service
@RequiredArgsConstructor
public class StorageService {

    private final StorageProperties properties;

    private Path rootFor(String apiKey) {
        return Paths.get(properties.getBaseDir(), sanitize(apiKey)).toAbsolutePath().normalize();
    }

    /** Speichert eine hochgeladene Datei in einem Album. */
    public FileInfo store(String apiKey, String album, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(BAD_REQUEST, "File is empty");
        }
        String filename = sanitize(StringUtils.cleanPath(file.getOriginalFilename()));
        Path albumDir = rootFor(apiKey).resolve(sanitize(album)).normalize();
        try {
            Files.createDirectories(albumDir);
            Path target = albumDir.resolve(filename).normalize();
            if (!target.startsWith(albumDir)) {
                throw new ResponseStatusException(BAD_REQUEST, "Invalid path");
            }
            try (var in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return new FileInfo(sanitize(album), filename, file.getSize());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store file", e);
        }
    }

    /** Lädt eine Datei als Resource zum Download. */
    public Resource load(String apiKey, String album, String filename) {
        Path target = resolveExisting(apiKey, album, filename);
        try {
            return new UrlResource(target.toUri());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read file", e);
        }
    }

    /** Listet alle Dateien eines API-Keys (optional auf ein Album gefiltert). */
    public List<FileInfo> list(String apiKey, String album) {
        Path root = (album == null || album.isBlank())
                ? rootFor(apiKey)
                : rootFor(apiKey).resolve(sanitize(album));
        if (!Files.exists(root)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(root)) {
            Path base = rootFor(apiKey);
            return stream.filter(Files::isRegularFile)
                    .map(p -> {
                        Path rel = base.relativize(p);
                        String albumName = rel.getNameCount() > 1 ? rel.getName(0).toString() : "";
                        long size;
                        try {
                            size = Files.size(p);
                        } catch (IOException e) {
                            size = -1;
                        }
                        return new FileInfo(albumName, p.getFileName().toString(), size);
                    })
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not list files", e);
        }
    }

    /** Löscht eine Datei. */
    public void delete(String apiKey, String album, String filename) {
        Path target = resolveExisting(apiKey, album, filename);
        try {
            Files.delete(target);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete file", e);
        }
    }

    private Path resolveExisting(String apiKey, String album, String filename) {
        Path albumDir = rootFor(apiKey).resolve(sanitize(album)).normalize();
        Path target = albumDir.resolve(sanitize(filename)).normalize();
        if (!target.startsWith(rootFor(apiKey)) || !Files.exists(target) || !Files.isRegularFile(target)) {
            throw new ResponseStatusException(NOT_FOUND, "File not found");
        }
        return target;
    }

    /** Verhindert Path-Traversal (../) und Trennzeichen. */
    private String sanitize(String value) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Name must not be empty");
        }
        String cleaned = value.replace("\\", "/");
        cleaned = cleaned.substring(cleaned.lastIndexOf('/') + 1);
        if (cleaned.contains("..") || cleaned.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid name: " + value);
        }
        return cleaned;
    }
}
