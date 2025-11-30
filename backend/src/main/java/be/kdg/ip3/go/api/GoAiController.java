package be.kdg.ip3.go.api;

import be.kdg.ip3.go.ai.MockAiPlayer;
import be.kdg.ip3.go.api.dto.AiGameStateRequest;
import be.kdg.ip3.go.api.dto.AiMoveResponse;
import be.kdg.ip3.go.application.GoGameService;
import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/go_game/ai")
public class GoAiController {

    private static final Logger log = LoggerFactory.getLogger(GoAiController.class);
    private final GoGameService goGameService;
    private final MockAiPlayer mockAiPlayer;

    public GoAiController(GoGameService goGameService, MockAiPlayer mockAiPlayer) {
        this.goGameService = goGameService;
        this.mockAiPlayer = mockAiPlayer;
    }

    /**
     * Get the current game state in AI-friendly JSON format.
     * 
     * Example response:
     * {
     *   "gameId": "550e9602-d75d-46ce-83b2-341bb17041eb",
     *   "gameName": "go",
     *   "boardSize": 19,
     *   "board": [
     *     ["EMPTY", "BLACK", "WHITE", ...],
     *     ...
     *   ],
     *   "currentPlayer": "BLACK",
     *   "komi": 7.5,
     *   "blackCaptures": 5,
     *   "whiteCaptures": 3,
     *   "consecutivePasses": 0,
     *   "lastMove": [3, 4],
     *   "moveHistory": [[2,4], [3,3], ...]
     * }
     */
    @GetMapping("/games/{gameId}/state")
    public ResponseEntity<AiGameStateRequest> getAiGameState(@PathVariable String gameId) {
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        
        log.info("AI requesting game state for game {}", cleanGameId);
        
        GoGame game = goGameService.findById(GameId.of(cleanGameId));
        AiGameStateRequest stateRequest = AiGameStateRequest.from(game, null, List.of());
        
        return ResponseEntity.ok(stateRequest);
    }

    /**
     * Request a move from the mock AI player.
     * This endpoint can be used to test AI integration.
     * 
     * Returns:
     * {
     *   "move": { "row": 3, "col": 5 },
     *   "pass": false,
     *   "resign": false,
     *   "confidence": 0.85,
     *   "reasoning": "Capturing move at position (3,5)"
     * }
     */
    @PostMapping("/games/{gameId}/suggest-move")
    public ResponseEntity<AiMoveResponse> suggestMove(@PathVariable String gameId) {
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        
        log.info("AI move suggestion requested for game {}", cleanGameId);
        
        GoGame game = goGameService.findById(GameId.of(cleanGameId));
        
        AiGameStateRequest stateRequest = AiGameStateRequest.from(game, null, List.of());
        
        AiMoveResponse response = mockAiPlayer.generateMoveFromJson(stateRequest);
        
        log.info("AI suggested move for game {}: {}", cleanGameId, response);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint for external AI to submit a move decision.
     * 
     * Request body:
     * {
     *   "move": { "row": 3, "col": 5 },
     *   "pass": false,
     *   "resign": false
     * }
     * 
     * This is mainly for documentation/testing purposes.
     * The actual move execution should go through the main game controller.
     */
    @PostMapping("/games/{gameId}/validate-move")
    public ResponseEntity<ValidationResponse> validateMove(
            @PathVariable String gameId,
            @RequestBody AiMoveResponse moveResponse) {
        
        String cleanGameId = gameId.startsWith("lobby-") ? gameId.substring(6) : gameId;
        
        log.info("Validating AI move for game {}: {}", cleanGameId, moveResponse);
        
        GoGame game = goGameService.findById(GameId.of(cleanGameId));
        
        if (moveResponse.isPass()) {
            return ResponseEntity.ok(new ValidationResponse(true, "Pass is a valid move"));
        }
        
        if (moveResponse.isResign()) {
            return ResponseEntity.ok(new ValidationResponse(true, "Resign is a valid move"));
        }
        
        if (moveResponse.move() == null) {
            return ResponseEntity.ok(new ValidationResponse(false, "No move specified"));
        }
        
        int row = moveResponse.move().row();
        int col = moveResponse.move().col();
        
        if (row < 0 || row >= game.getBoardSize() || col < 0 || col >= game.getBoardSize()) {
            return ResponseEntity.ok(new ValidationResponse(false, 
                    "Move out of bounds: (" + row + "," + col + ")"));
        }
        
        if (!game.getBoard().getStoneAt(be.kdg.ip3.go.domain.Position.of(row, col)).isEmpty()) {
            return ResponseEntity.ok(new ValidationResponse(false, 
                    "Position (" + row + "," + col + ") is already occupied"));
        }
        
        try {
            game.getBoard().withMove(
                    be.kdg.ip3.go.domain.Position.of(row, col), 
                    game.getCurrentPlayer()
            );
            return ResponseEntity.ok(new ValidationResponse(true, "Move is valid"));
        } catch (IllegalStateException e) {
            return ResponseEntity.ok(new ValidationResponse(false, e.getMessage()));
        }
    }

    public record ValidationResponse(boolean valid, String message) {}
}
