package ch.bbw.bbwuploadstorage.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Konfiguriert das Basisverzeichnis für den Datei-Storage.
 * Wert kommt aus "storage.base-dir" (z.B. via .env.local / Umgebungsvariable
 * STORAGE_BASE_DIR oder application.properties).
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {

    private String baseDir = "./storage";
}
