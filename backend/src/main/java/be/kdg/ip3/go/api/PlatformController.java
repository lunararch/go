package be.kdg.ip3.go.api;

import be.kdg.ip3.go.api.dto.AchievementDto;
import be.kdg.ip3.go.api.dto.RegisterGameRequest;
import be.kdg.ip3.go.api.dto.RegisterGameResponse;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameRegisteredMessage;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

//@RestController
//@RequestMapping("/api/platform")
//public class PlatformController {
//
//    private static final Logger log = LoggerFactory.getLogger(PlatformController.class);
//    private final GameEventPublisher eventPublisher;
//
//    public PlatformController(GameEventPublisher eventPublisher) {
//        this.eventPublisher = eventPublisher;
//    }
//
//    @PostMapping("/register/{gameId}")
//    public ResponseEntity<RegisterGameResponse> registerGame(
//            @PathVariable String gameId,
//            @Valid @RequestBody RegisterGameRequest request) {
//
//        log.info("Registering Go game {} to platform with frontend URL: {}", gameId, request.frontendUrl());
//
//        try {
//            String registrationId = UUID.randomUUID().toString();
//            String pictureUrl = "https://upload.wikimedia.org/wikipedia/commons/2/2a/FloorGoban.JPG";
//
//            List<AchievementDto> achievements = getGoAchievements();
//
//            GameRegisteredMessage message = GameRegisteredMessage.create(
//                    registrationId,
//                    "Go",
//                    "Classic strategy board game of territorial control",
//                    "1.0.0",
//                    request.frontendUrl(),
//                    pictureUrl,
//                    achievements
//            );
//
//            eventPublisher.publishGameRegistered(message);
//
//            log.info("Successfully registered Go game {} with registration ID: {}", gameId, registrationId);
//
//            return ResponseEntity.ok(RegisterGameResponse.success(registrationId));
//
//        } catch (Exception e) {
//            log.error("Failed to register Go game {} to platform", gameId, e);
//            return ResponseEntity.internalServerError()
//                    .body(RegisterGameResponse.error("Failed to register game: " + e.getMessage()));
//        }
//    }
//
//    private List<AchievementDto> getGoAchievements() {
//        return List.of(
//                new AchievementDto("FIRST_CAPTURE", "First Capture", "Capture your first stone"),
//                new AchievementDto("TERRITORY_BUILDER", "Territory Builder", "Control at least 30 points of territory"),
//                new AchievementDto("QUICK_THINKER", "Quick Thinker", "Make a move in under 10 seconds"),
//                new AchievementDto("RESIGNED", "Resigned", "Resign from a game"),
//                new AchievementDto("VICTORY", "Victory", "Win a game"),
//                new AchievementDto("LARGE_CAPTURE", "Large Capture", "Capture 5 or more stones in one move"),
//                new AchievementDto("PASS_MASTER", "Pass Master", "Successfully pass and enter scoring phase"),
//                new AchievementDto("CORNER_CONTROL", "Corner Control", "Secure all four corners")
//        );
//    }
//}
