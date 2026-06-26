package ch.bbw.bbwuploadstorage.security;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hält die gültigen API-Keys in einer In-Memory-Liste.
 * Wird durch den {@link ApiKeyInitializer} (ApplicationRunner) befüllt.
 */
@Component
public class ApiKeyStore {

    private final Set<String> apiKeys = ConcurrentHashMap.newKeySet();
    public void add(String apiKey) {
        apiKeys.add(apiKey);
    }
    public boolean isValid(String apiKey) {
        return apiKey != null && apiKeys.contains(apiKey);
    }
    public Set<String> all() {
        return Set.copyOf(apiKeys);
    }
}
