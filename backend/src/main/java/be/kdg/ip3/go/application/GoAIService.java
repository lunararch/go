package be.kdg.ip3.go.application;

import be.kdg.ip3.go.ai.MockAiPlayer;
import be.kdg.ip3.go.api.dto.AiMoveResponseDto;
import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.exceptions.GameNotFoundException;
import be.kdg.ip3.go.infrastructure.cache.GameCacheService;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.MoveMadeEvent;
import be.kdg.ip3.go.shared.ProfileId;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class GoAIService {

    private static final Logger log = LoggerFactory.getLogger(GoAIService.class);
    public static final String AI_PLAYER_PREFIX = "AI-";

    private final GoGameRepository gameRepository;
    private final GameCacheService cacheService;
    private final GameEventPublisher eventPublisher;
    private final MockAiPlayer mockAiPlayer;

    public GoAIService(GoGameRepository gameRepository, 
                       GameCacheService cacheService,
                       GameEventPublisher eventPublisher,
                       MockAiPlayer mockAiPlayer) {
        this.gameRepository = gameRepository;
        this.cacheService = cacheService;
        this.eventPublisher = eventPublisher;
        this.mockAiPlayer = mockAiPlayer;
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
            AiMoveResponseDto response = mockAiPlayer.generateMove(game, currentPlayer);
            log.info("AI move generated for game {}: status={}", gameId.id(), response.gameStatus());

            if (response.gameStatus() == AiMoveResponseDto.AiGameStatus.MOVE_FOUND 
                    && response.row() != null && response.col() != null) {
                
                Position position = Position.of(response.row(), response.col());
                
                log.info("AI placing stone at ({}, {})", response.row(), response.col());
                
                int capturesBefore = currentPlayer == StoneColor.BLACK
                        ? game.getBlackCaptures()
                        : game.getWhiteCaptures();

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
                        response.row(),
                        response.col(),
                        currentPlayer.name(),
                        capturedStones
                );
                eventPublisher.publishMoveMade(event);

                log.info("AI move executed successfully for game {}. Captured {} stones.", 
                        gameId.id(), capturedStones);
                
                return game;

            } else if (response.gameStatus() == AiMoveResponseDto.AiGameStatus.PASS 
                    || response.gameStatus() == AiMoveResponseDto.AiGameStatus.NO_VALID_MOVES) {
                
                log.warn("AI has no valid moves for {} - passing turn", currentPlayer);

                game.passInternal();
                
                gameRepository.save(game);
                cacheService.cacheGame(game);

                log.info("AI passed. Consecutive passes: {}", game.getConsecutivePasses());
                
                return game;

            } else {
                log.warn("AI returned unexpected status: {}", response.gameStatus());
                return game;
            }

        } catch (Exception e) {
            log.error("Error generating/executing AI move for game {}: {}", gameId.id(), e.getMessage(), e);
            throw new RuntimeException("Failed to execute AI move: " + e.getMessage(), e);
        }
    }

//    public boolean isCurrentPlayerAi(GameId gameId) {
//        GoGame game = gameRepository.findById(gameId)
//                .orElseThrow(() -> new GameNotFoundException(gameId.id()));
//
//        String currentPlayerId = game.getCurrentPlayer() == StoneColor.BLACK
//                ? game.getBlackPlayerId()
//                : game.getWhitePlayerId();
//
//        return isAiPlayer(currentPlayerId);
//    }
}
