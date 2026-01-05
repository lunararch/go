package be.kdg.ip3.go.infrastructure.client;

import be.kdg.ip3.go.ai.MockAiPlayer;
import be.kdg.ip3.go.api.dto.AiMoveResponseDto;
import be.kdg.ip3.go.api.dto.ExternalAiMoveRequest;
import be.kdg.ip3.go.api.dto.ExternalAiMoveResponse;
import be.kdg.ip3.go.config.AiServiceConfig;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.Position;
import be.kdg.ip3.go.domain.StoneColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class AiPlayerClient {

    private static final Logger log = LoggerFactory.getLogger(AiPlayerClient.class);

    private final RestTemplate restTemplate;
    private final AiServiceConfig aiServiceConfig;
    private final MockAiPlayer mockAiPlayer;

    public AiPlayerClient(RestTemplate aiRestTemplate, AiServiceConfig aiServiceConfig, MockAiPlayer mockAiPlayer) {
        this.restTemplate = aiRestTemplate;
        this.aiServiceConfig = aiServiceConfig;
        this.mockAiPlayer = mockAiPlayer;
    }

    public Optional<AiMoveResponseDto> requestMove(GoGame game, StoneColor aiColor) {
        ExternalAiMoveRequest request = buildRequest(game);

        if (!aiServiceConfig.isEnabled()) {
            log.info("AI service is disabled, using mock AI for game {}", game.getGameId().id());
            return Optional.of(mockAiPlayer.generateMove(game, aiColor));
        }

        String url = aiServiceConfig.getMoveUrl();
        log.info("Requesting AI move for game {} from {}", game.getGameId().id(), url);
        log.debug("AI request payload: {}", request);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (aiServiceConfig.getApiKey() != null && !aiServiceConfig.getApiKey().isEmpty()) {
                headers.set("X-API-Key", aiServiceConfig.getApiKey());
            }

            HttpEntity<ExternalAiMoveRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<ExternalAiMoveResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    ExternalAiMoveResponse.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                ExternalAiMoveResponse aiResponse = response.getBody();
                log.info("AI move received for game {}: row={}, col={}, pass={}, resign={}, status={}",
                        game.getGameId().id(), aiResponse.row(), aiResponse.col(),
                        aiResponse.isPass(), aiResponse.isResign(), aiResponse.gameStatus());

                return Optional.of(aiResponse.toInternalDto());
            } else {
                log.warn("AI service returned non-success status {} for game {}, falling back to mock AI",
                        response.getStatusCode(), game.getGameId().id());
                return Optional.of(mockAiPlayer.generateMove(game, aiColor));
            }

        } catch (RestClientException e) {
            log.warn("Failed to request AI move for game {}: {}. Falling back to mock AI.",
                    game.getGameId().id(), e.getMessage());
            return Optional.of(mockAiPlayer.generateMove(game, aiColor));
        }
    }

    public List<Position> requestCandidateMoves(GoGame game, StoneColor aiColor, int maxCandidates) {
        log.info("Requesting {} candidate moves for AI {} in game {}", maxCandidates, aiColor, game.getGameId().id());
        return mockAiPlayer.getCandidateMoves(game, aiColor, maxCandidates);
    }

    private ExternalAiMoveRequest buildRequest(GoGame game) {
        String[][] board = game.getBoard().toStringArray();

        List<int[]> moveHistory = new ArrayList<>();

        int[] lastMove = moveHistory.isEmpty() ? null : moveHistory.getLast();

        return new ExternalAiMoveRequest(
                game.getGameId().id(),
                "GO",
                game.getBoardSize(),
                board,
                game.getCurrentPlayer().name(),
                game.getWhitePlayerId().id().startsWith("AI") ? "WHITE" : "BLACK",
                game.getKomi(),
                game.getBlackCaptures(),
                game.getWhiteCaptures(),
                game.getConsecutivePasses(),
                lastMove,
                moveHistory
        );
    }
}
