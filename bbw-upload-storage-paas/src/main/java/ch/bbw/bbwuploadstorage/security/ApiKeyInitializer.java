package ch.bbw.bbwuploadstorage.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Initialisiert beim Start die hart codierten API-Keys.
 * Jeder Key bekommt einen eigenen, isolierten Storage-Bereich.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyInitializer implements ApplicationRunner {

    private final ApiKeyStore apiKeyStore;

    @Override
    public void run(ApplicationArguments args) {
        apiKeyStore.add("learner-alice-key-123");
        apiKeyStore.add("learner-bob-key-456");
        apiKeyStore.add("teacher-key-789");
        log.info("Initialized {} API key(s)", apiKeyStore.all().size());
    }
}
