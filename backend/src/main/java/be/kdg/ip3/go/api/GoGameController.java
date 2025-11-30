package be.kdg.ip3.go.api;

import be.kdg.ip3.go.api.dto.CreateGameRequest;
import be.kdg.ip3.go.api.dto.GameStateResponse;
import be.kdg.ip3.go.api.dto.GoGameDto;
import be.kdg.ip3.go.api.dto.MakeMoveRequest;
import be.kdg.ip3.go.api.dto.PositionRequest;
import be.kdg.ip3.go.api.dto.ScoreResponse;
import be.kdg.ip3.go.application.GoAIService;
import be.kdg.ip3.go.application.GoGameService;
import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.Position;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/go_game")
public class GoGameController {

    private static final Logger log = LoggerFactory.getLogger(GoGameController.class);
    private final GoGameService goGameService;
    private final GoAIService goAIService;

    public GoGameController(GoGameService goGameService, GoAIService goAIService) {
        this.goGameService = goGameService;
        this.goAIService = goAIService;
    }

    @PostMapping
    public ResponseEntity<GoGameDto> createGame(
            @Valid @RequestBody CreateGameRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        log.info("Creating game with request: {}", request);
        
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        log.info("Authenticated user ID: {}", authenticatedUserId);

        try {
            GoGame game;
            if (request.gameId() != null && !request.gameId().isBlank()) {
                String gameIdStr = request.gameId();
                if (gameIdStr.startsWith("lobby-")) {
                    gameIdStr = gameIdStr.substring(6);
                }
                log.info("Creating game with ID: {}", gameIdStr);
                game = goGameService.createGame(
                        GameId.of(gameIdStr),
                        request.blackPlayerId(),
                        request.whitePlayerId(),
                        request.boardSize(),
                        request.komi()
                );
            } else {
                game = goGameService.createGame(
                        request.blackPlayerId(),
                        request.whitePlayerId(),
                        request.boardSize(),
                        request.komi()
                );
            }

            log.info("Game created successfully: {}", game.getGameId());
            return ResponseEntity.ok(GoGameDto.from(game));
        } catch (Exception e) {
            log.error("Error creating game: ", e);
            throw e;
        }
    }

    @GetMapping("/games/{gameId}")
    public ResponseEntity<GoGameDto> getGame(@PathVariable String gameId) {
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        log.info("Getting game with ID: {}", cleanGameId);
        GoGame game = goGameService.findById(GameId.of(cleanGameId));
        return ResponseEntity.ok(GoGameDto.from(game));
    }

    @GetMapping("/games/{gameId}/state")
    public ResponseEntity<GameStateResponse> getGameState(@PathVariable String gameId) {
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        log.info("Getting game state for ID: {}", cleanGameId);
        GoGame game = goGameService.findById(GameId.of(cleanGameId));
        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/moves")
    public ResponseEntity<GameStateResponse> makeMove(
            @PathVariable String gameId,
            @Valid @RequestBody MakeMoveRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        Position position = Position.of(request.row(), request.col());
        
        log.info("Making move at ({}, {}) for game {} by user {}", 
                request.row(), request.col(), cleanGameId, authenticatedUserId);
        
        GoGame game = goGameService.makeMove(
                GameId.of(cleanGameId),
                position,
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/pass")
    public ResponseEntity<GameStateResponse> pass(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        
        log.info("Player {} passing for game {}", authenticatedUserId, cleanGameId);
        
        GoGame game = goGameService.pass(
                GameId.of(cleanGameId),
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/resume")
    public ResponseEntity<GameStateResponse> resumeGame(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        
        log.info("Player {} requesting to resume game {}", authenticatedUserId, cleanGameId);
        
        GoGame game = goGameService.resumeGame(
                GameId.of(cleanGameId),
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/dead-stones/toggle")
    public ResponseEntity<GameStateResponse> toggleDeadStone(
            @PathVariable String gameId,
            @RequestBody @Valid PositionRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        
        log.info("Player {} toggling dead stone at ({},{}) in game {}", 
                authenticatedUserId, request.row(), request.col(), cleanGameId);
        
        GoGame game = goGameService.toggleDeadStone(
                GameId.of(cleanGameId),
                request.row(),
                request.col(),
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/dead-stones/confirm")
    public ResponseEntity<GameStateResponse> confirmDeadStones(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        
        log.info("Player {} confirming dead stones in game {}", authenticatedUserId, cleanGameId);
        
        GoGame game = goGameService.confirmDeadStones(
                GameId.of(cleanGameId),
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/ai/execute-move")
    public ResponseEntity<GameStateResponse> executeAiMove(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        String authenticatedUserId = jwt != null ? jwt.getClaimAsString("sub") : null;
        
        log.info("AI move execution requested for game {} by user {}", cleanGameId, authenticatedUserId);
        
        GoGame game = goAIService.requestAndExecuteAiMove(GameId.of(cleanGameId));
        
        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @GetMapping("/games/{gameId}/score")
    public ResponseEntity<ScoreResponse> getScore(@PathVariable String gameId) {
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        
        log.info("Getting score for game {}", cleanGameId);
        
        ScoringResult result = goGameService.calculateScore(GameId.of(cleanGameId));
        
        return ResponseEntity.ok(ScoreResponse.from(result));
    }
}
