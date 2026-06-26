package ch.bbw.bbwuploadstorage.controller;

import ch.bbw.bbwuploadstorage.model.FileInfo;
import ch.bbw.bbwuploadstorage.security.ApiKeyAuthFilter;
import ch.bbw.bbwuploadstorage.service.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST-API für den Up-/Download, die Auflistung und das Löschen von Dateien.
 * Der API-Key wird vom {@link ApiKeyAuthFilter} geprüft und als
 * Request-Attribut bereitgestellt.
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "Datei-Management API")
public class FileController {

    private final StorageService storageService;

    private String apiKey(HttpServletRequest request) {
        return (String) request.getAttribute(ApiKeyAuthFilter.API_KEY_ATTRIBUTE);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Datei hochladen",
            description = "Lädt eine Datei in das angegebene Album hoch"
    )
    @ApiResponse(responseCode = "200", description = "Datei erfolgreich hochgeladen",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = FileInfo.class)))
    @ApiResponse(responseCode = "400", description = "Ungültige Parameter")
    @ApiResponse(responseCode = "401", description = "Authentifizierung erforderlich")
    public ResponseEntity<FileInfo> upload(@RequestParam("album") @Parameter(description = "Album-Name") String album,
                                           @RequestParam("file") @Parameter(description = "Zu uploadende Datei") MultipartFile file,
                                           HttpServletRequest request) {
        FileInfo info = storageService.store(apiKey(request), album, file);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/{album}/{filename}")
    @Operation(
            summary = "Datei herunterladen",
            description = "Lädt eine Datei aus dem angegebenen Album herunter"
    )
    @ApiResponse(responseCode = "200", description = "Datei erfolgreich heruntergeladen",
            content = @Content(mediaType = "application/octet-stream"))
    @ApiResponse(responseCode = "404", description = "Datei nicht gefunden")
    @ApiResponse(responseCode = "401", description = "Authentifizierung erforderlich")
    public ResponseEntity<Resource> download(@PathVariable @Parameter(description = "Album-Name") String album,
                                             @PathVariable @Parameter(description = "Dateiname") String filename,
                                             HttpServletRequest request) {
        Resource resource = storageService.load(apiKey(request), album, filename);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @GetMapping
    @Operation(
            summary = "Dateien auflisten",
            description = "Listet alle Dateien auf, optional gefiltert nach Album"
    )
    @ApiResponse(responseCode = "200", description = "Liste der Dateien erfolgreich abgerufen",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = FileInfo.class)))
    @ApiResponse(responseCode = "401", description = "Authentifizierung erforderlich")
    public ResponseEntity<List<FileInfo>> list(@RequestParam(value = "album", required = false) @Parameter(description = "Optionaler Album-Filter") String album,
                                               HttpServletRequest request) {
        return ResponseEntity.ok(storageService.list(apiKey(request), album));
    }

    @DeleteMapping("/{album}/{filename}")
    @Operation(
            summary = "Datei löschen",
            description = "Löscht eine Datei aus dem angegebenen Album"
    )
    @ApiResponse(responseCode = "204", description = "Datei erfolgreich gelöscht")
    @ApiResponse(responseCode = "404", description = "Datei nicht gefunden")
    @ApiResponse(responseCode = "401", description = "Authentifizierung erforderlich")
    public ResponseEntity<Void> delete(@PathVariable @Parameter(description = "Album-Name") String album,
                                       @PathVariable @Parameter(description = "Dateiname") String filename,
                                       HttpServletRequest request) {
        storageService.delete(apiKey(request), album, filename);
        return ResponseEntity.noContent().build();
    }
}
