package be.kdg.ip3.go.application;

import be.kdg.ip3.go.api.dto.AiMoveResponseDto;
import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.exceptions.GameNotFoundException;
import be.kdg.ip3.go.infrastructure.cache.GameCacheService;
import be.kdg.ip3.go.infrastructure.client.AiPlayerClient;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.MoveMadeEvent;
import be.kdg.ip3.go.shared.ProfileId;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class GoAIService {

    private static final Logger log = LoggerFactory.getLogger(GoAIService.class);
    public static final String AI_PLAYER_PREFIX = "AI-";

    private final GoGameRepository gameRepository;
    private final GameCacheService cacheService;
    private final GameEventPublisher eventPublisher;
    private final AiPlayerClient aiPlayerClient;

    public GoAIService(GoGameRepository gameRepository,
                       GameCacheService cacheService,
                       GameEventPublisher eventPublisher,
                       AiPlayerClient aiPlayerClient) {
        this.gameRepository = gameRepository;
        this.cacheService = cacheService;
        this.eventPublisher = eventPublisher;
        this.aiPlayerClient = aiPlayerClient;
    }

    public static boolean isAiPlayer(String playerId) {
        return playerId != null && playerId.startsWith(AI_PLAYER_PREFIX);
    }

    public GoGame requestAndExecuteAiMove(GameId gameId) {
        log.info("Requesting and executing AI move for game: {}", gameId.id());

        GoGame game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId.id()));

        if (game.getStatus().isFinished()) {
            log.info("Game {} is already finished", gameId.id());
            return game;
        }

        StoneColor currentPlayer = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentPlayer == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();

        log.info("AI move for game {}: CurrentPlayer={}, PlayerId={}",
                gameId.id(), currentPlayer, currentPlayerId);

        try {
            AiMoveResponseDto response = aiPlayerClient.requestMove(game, currentPlayer)
                    .orElseThrow(() -> new RuntimeException("No AI response received"));
            log.info("AI move generated for game {}: status={}", gameId.id(), response.gameStatus());

            if (response.gameStatus() == AiMoveResponseDto.AiGameStatus.MOVE_FOUND
                    && response.row() != null && response.col() != null) {
                
                Position position = Position.of(response.row(), response.col());
                return tryExecuteAiMove(game, gameId, currentPlayer, currentPlayerId, position);

            } else if (response.gameStatus() == AiMoveResponseDto.AiGameStatus.PASS
                    || response.gameStatus() == AiMoveResponseDto.AiGameStatus.NO_VALID_MOVES) {
                
                return executeAiPass(game, gameId, currentPlayer);

            } else {
                log.warn("AI returned unexpected status: {}", response.gameStatus());
                return game;
            }

        } catch (Exception e) {
            log.error("Error generating/executing AI move for game {}: {}", gameId.id(), e.getMessage(), e);
            throw new RuntimeException("Failed to execute AI move: " + e.getMessage(), e);
        }
    }

    private GoGame tryExecuteAiMove(GoGame game, GameId gameId, StoneColor currentPlayer, 
                                     ProfileId currentPlayerId, Position position) {
        log.info("AI attempting to place stone at ({}, {})", position.row(), position.col());
        
        int capturesBefore = currentPlayer == StoneColor.BLACK
                ? game.getBlackCaptures()
                : game.getWhiteCaptures();

        try {
            game.makeMoveInternal(position);

            int capturesAfter = currentPlayer == StoneColor.BLACK
                    ? game.getBlackCaptures()
                    : game.getWhiteCaptures();
            int capturedStones = capturesAfter - capturesBefore;

            gameRepository.save(game);
            cacheService.cacheGame(game);

            MoveMadeEvent event = new MoveMadeEvent(
                    gameId.id(),
                    currentPlayerId.id(),
                    position.row(),
                    position.col(),
                    currentPlayer.name(),
                    capturedStones
            );
            eventPublisher.publishMoveMade(event);

            log.info("AI move executed successfully for game {}. Captured {} stones.",
                    gameId.id(), capturedStones);
            
            return game;
            
        } catch (IllegalStateException | IllegalArgumentException e) {
            log.warn("AI move at ({}, {}) failed: {}. Trying alternative moves...", 
                    position.row(), position.col(), e.getMessage());
            
            return tryAlternativeMoves(game, gameId, currentPlayer, currentPlayerId);
        }
    }

    private GoGame tryAlternativeMoves(GoGame game, GameId gameId, StoneColor currentPlayer, 
                                        ProfileId currentPlayerId) {
        List<Position> candidateMoves = aiPlayerClient.requestCandidateMoves(game, currentPlayer, 10);
        
        if (candidateMoves.isEmpty()) {
            log.warn("AI has no alternative moves for {} - passing turn", currentPlayer);
            return executeAiPass(game, gameId, currentPlayer);
        }
        
        log.info("AI trying {} alternative moves", candidateMoves.size());
        
        for (Position candidate : candidateMoves) {
            try {
                log.info("AI trying alternative move at ({}, {})", candidate.row(), candidate.col());
                
                int capturesBefore = currentPlayer == StoneColor.BLACK
                        ? game.getBlackCaptures()
                        : game.getWhiteCaptures();

                game.makeMoveInternal(candidate);

                int capturesAfter = currentPlayer == StoneColor.BLACK
                        ? game.getBlackCaptures()
                        : game.getWhiteCaptures();
                int capturedStones = capturesAfter - capturesBefore;

                gameRepository.save(game);
                cacheService.cacheGame(game);

                MoveMadeEvent event = new MoveMadeEvent(
                        gameId.id(),
                        currentPlayerId.id(),
                        candidate.row(),
                        candidate.col(),
                        currentPlayer.name(),
                        capturedStones
                );
                eventPublisher.publishMoveMade(event);

                log.info("AI alternative move executed successfully at ({}, {}). Captured {} stones.",
                        candidate.row(), candidate.col(), capturedStones);
                
                return game;
                
            } catch (IllegalStateException | IllegalArgumentException e) {
                log.debug("Alternative move at ({}, {}) also failed: {}", 
                        candidate.row(), candidate.col(), e.getMessage());
            }
        }
        
        log.warn("All {} AI candidate moves failed for {} - passing turn", candidateMoves.size(), currentPlayer);
        return executeAiPass(game, gameId, currentPlayer);
    }

    private GoGame executeAiPass(GoGame game, GameId gameId, StoneColor currentPlayer) {
        log.warn("AI {} is passing turn", currentPlayer);

        game.passInternal();
        
        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("AI passed. Consecutive passes: {}", game.getConsecutivePasses());
        
        return game;
    }
}
