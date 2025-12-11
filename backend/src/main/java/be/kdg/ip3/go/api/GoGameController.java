package be.kdg.ip3.go.api;

import be.kdg.ip3.go.api.dto.*;
import be.kdg.ip3.go.application.GoAchievementService;
import be.kdg.ip3.go.application.GoAIService;
import be.kdg.ip3.go.application.GoGameService;
import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.Position;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import be.kdg.ip3.go.shared.ProfileId;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/go_game")
public class GoGameController {

    private static final Logger log = LoggerFactory.getLogger(GoGameController.class);
    private final GoGameService goGameService;
    private final GoAIService goAIService;
    private final GoAchievementService achievementService;

    public GoGameController(GoGameService goGameService, GoAIService goAIService, GoAchievementService achievementService) {
        this.goGameService = goGameService;
        this.goAIService = goAIService;
        this.achievementService = achievementService;
    }

    @PostMapping
    public ResponseEntity<GoGameDto> createGame(
            @Valid @RequestBody CreateGameRequest request) {

        log.info("Creating new Go game between players {} and {} with gameId {}",
                request.blackPlayerId(), request.whitePlayerId(), request.gameId());

        GameId gameId = request.gameId() != null && !request.gameId().isBlank()
                ? GameId.of(request.gameId())
                : null;
        
        GoGame game = goGameService.createGame(
                gameId,
                ProfileId.of(request.blackPlayerId()),
                ProfileId.of(request.whitePlayerId()),
                request.boardSize(),
                request.komi(),
                request.timeControlMinutes()
        );
        return ResponseEntity.ok(GoGameDto.from(game));
    }

    @GetMapping("/games/{gameId}")
    public ResponseEntity<GoGameDto> getGame(@PathVariable String gameId) {
        log.info("Getting game with ID: {}", gameId);
        GoGame game = goGameService.findById(GameId.of(gameId));
        return ResponseEntity.ok(GoGameDto.from(game));
    }

    @GetMapping("/games/{gameId}/state")
    public ResponseEntity<GameStateResponse> getGameState(@PathVariable String gameId) {
        log.info("Getting game state for ID: {}", gameId);
        GoGame game = goGameService.findById(GameId.of(gameId));
        GameStateResponse response = GameStateResponse.from(game);
        
        // Add new achievements to response
        Map<String, Set<String>> newAchievements = achievementService.getAndClearNewAchievements(gameId);
        response = new GameStateResponse(
                response.gameId(),
                response.board(),
                response.boardSize(),
                response.currentPlayer(),
                response.status(),
                response.blackCaptures(),
                response.whiteCaptures(),
                response.komi(),
                response.consecutivePasses(),
                response.deadStones(),
                response.blackPlayerConfirmed(),
                response.whitePlayerConfirmed(),
                response.bothPlayersReady(),
                newAchievements.entrySet().stream()
                        .collect(java.util.stream.Collectors.toMap(
                                Map.Entry::getKey,
                                e -> List.copyOf(e.getValue())
                        ))
        );
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/games/{gameId}/moves")
    public ResponseEntity<GameStateResponse> makeMove(
            @PathVariable String gameId,
            @Valid @RequestBody MakeMoveRequest request) {

        Position position = Position.of(request.row(), request.col());

        log.info("Making move at ({},{}) in game {}",
                request.row(), request.col(), gameId);

        GoGame game = goGameService.makeMove(
                GameId.of(gameId),
                position
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/pass")
    public ResponseEntity<GameStateResponse> pass(
            @PathVariable String gameId) {

        log.info("Player passing for game {}", gameId);

        GoGame game = goGameService.pass(
                GameId.of(gameId)
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/resume")
    public ResponseEntity<GameStateResponse> resumeGame(
            @PathVariable String gameId) {

        log.info("Requesting to resume game {}", gameId);

        GoGame game = goGameService.resumeGame(
                GameId.of(gameId)
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/dead-stones/toggle")
    public ResponseEntity<GameStateResponse> toggleDeadStone(
            @PathVariable String gameId,
            @RequestBody @Valid PositionRequest request) {

        log.info("Toggling dead stone at ({},{}) in game {}",
                request.row(), request.col(), gameId);

        GoGame game = goGameService.toggleDeadStone(
                GameId.of(gameId),
                request.row(),
                request.col()
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/dead-stones/confirm")
    public ResponseEntity<GameStateResponse> confirmDeadStones(
            @PathVariable String gameId) {

        log.info("Confirming dead stones in game {}", gameId);

        GoGame game = goGameService.confirmDeadStones(
                GameId.of(gameId)
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/resign")
    public ResponseEntity<GameStateResponse> resign(
            @PathVariable String gameId) {

        log.info("Player resigning from game {}", gameId);

        GoGame game = goGameService.resign(
                GameId.of(gameId)
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/ai/execute-move")
    public ResponseEntity<GameStateResponse> executeAiMove(
            @PathVariable String gameId) {

        log.info("AI move execution requested for game {}", gameId);

        GoGame game = goAIService.requestAndExecuteAiMove(GameId.of(gameId));

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @GetMapping("/games/{gameId}/score")
    public ResponseEntity<ScoreResponse> getScore(@PathVariable String gameId) {
        log.info("Getting score for game {}", gameId);

        ScoringResult result = goGameService.calculateScore(GameId.of(gameId));

        return ResponseEntity.ok(ScoreResponse.from(result));
    }
}
