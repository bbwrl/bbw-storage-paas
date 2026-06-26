package ch.bbw.bbwuploadstorage.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informationen über eine Datei im Storage")
public record FileInfo(
        @Schema(description = "Name des Albums, in dem die Datei gespeichert ist")
        String album,
        @Schema(description = "Dateiname")
        String filename,
        @Schema(description = "Dateigröße in Bytes")
        long sizeBytes
) {
}
