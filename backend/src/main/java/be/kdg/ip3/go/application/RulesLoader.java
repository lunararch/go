package be.kdg.ip3.go.application;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class RulesLoader {
    private static final Logger logger = LoggerFactory.getLogger(RulesLoader.class);

    private String rules;

    @PostConstruct
    public void loadRules() {
        try {
            ClassPathResource resource = new ClassPathResource("rules.md");
            rules = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            logger.info("✅ Loaded game rules ({} characters)", rules.length());
        } catch (IOException e) {
            logger.warn("⚠️ No rules.md found or failed to load - using empty rules");
            rules = null;
        }
    }

    public String getRules() {
        return rules;
    }
}
