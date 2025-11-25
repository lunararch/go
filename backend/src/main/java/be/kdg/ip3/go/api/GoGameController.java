package be.kdg.ip3.go.api;

import be.kdg.ip3.go.api.dto.CreateGameRequest;
import be.kdg.ip3.go.api.dto.GameStateResponse;
import be.kdg.ip3.go.api.dto.GoGameDto;
import be.kdg.ip3.go.api.dto.MakeMoveRequest;
import be.kdg.ip3.go.application.GoGameService;
import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.Position;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/go_game")
public class GoGameController {

    private final GoGameService goGameService;

    public GoGameController(GoGameService goGameService) {
        this.goGameService = goGameService;
    }

    @PostMapping
    public ResponseEntity<GoGameDto> createGame(
            @Valid @RequestBody CreateGameRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String authenticatedUserId = jwt.getClaimAsString("sub");

        GoGame game;
        if (request.gameId() != null && !request.gameId().isBlank()) {
            game = goGameService.createGame(
                    GameId.of(request.gameId()),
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

        return ResponseEntity.ok(GoGameDto.from(game));
    }

    @GetMapping("/games/{gameId}")
    public ResponseEntity<GoGameDto> getGame(@PathVariable String gameId) {
        GoGame game = goGameService.findById(GameId.of(gameId));
        return ResponseEntity.ok(GoGameDto.from(game));
    }

    @GetMapping("/games/{gameId}/state")
    public ResponseEntity<GameStateResponse> getGameState(@PathVariable String gameId) {
        GoGame game = goGameService.findById(GameId.of(gameId));
        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/moves")
    public ResponseEntity<GameStateResponse> makeMove(
            @PathVariable String gameId,
            @Valid @RequestBody MakeMoveRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String authenticatedUserId = jwt.getClaimAsString("sub");
        Position position = Position.of(request.row(), request.col());
        
        GoGame game = goGameService.makeMove(
                GameId.of(gameId),
                position,
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }

    @PostMapping("/games/{gameId}/pass")
    public ResponseEntity<GameStateResponse> pass(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String authenticatedUserId = jwt.getClaimAsString("sub");
        
        GoGame game = goGameService.pass(
                GameId.of(gameId),
                authenticatedUserId
        );

        return ResponseEntity.ok(GameStateResponse.from(game));
    }
}
