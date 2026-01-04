package be.kdg.ip3.go.application;

import be.kdg.ip3.go.api.dto.AchievementDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class AchievementLoader {
    private static final Logger logger = LoggerFactory.getLogger(AchievementLoader.class);
    
    private final ObjectMapper objectMapper;
    private List<AchievementDto> achievements = new ArrayList<>();

    public AchievementLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadAchievements() {
        try {
            ClassPathResource resource = new ClassPathResource("achievements.json");
            achievements = objectMapper.readValue(
                resource.getInputStream(),
                    new TypeReference<>() {
                    }
            );
            logger.info("✅ Loaded {} achievements for Go", achievements.size());
        } catch (IOException e) {
            logger.error("❌ Failed to load achievements.json", e);
            achievements = new ArrayList<>();
        }
    }

    public List<AchievementDto> getAchievements() {
        return new ArrayList<>(achievements);
    }
}
