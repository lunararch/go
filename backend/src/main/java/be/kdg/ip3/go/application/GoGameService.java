package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.exceptions.GameNotFoundException;
import be.kdg.ip3.go.infrastructure.cache.GameCacheService;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameStartedEvent;
import be.kdg.ip3.go.messaging.events.MoveMadeEvent;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@Transactional
public class GoGameService {

    private static final Logger log = LoggerFactory.getLogger(GoGameService.class);

    private final GoGameRepository gameRepository;
    private final GameCacheService cacheService;
    private final GameEventPublisher eventPublisher;

    public GoGameService(GoGameRepository gameRepository,
                         GameCacheService cacheService,
                         GameEventPublisher eventPublisher) {
        this.gameRepository = gameRepository;
        this.cacheService = cacheService;
        this.eventPublisher = eventPublisher;
    }

    public GoGame createGame(String blackPlayerId, String whitePlayerId, int boardSize, double komi) {
        log.info("Creating new Go game: black={}, white={}, size={}, komi={}",
                blackPlayerId, whitePlayerId, boardSize, komi);

        GoGame game = new GoGame(blackPlayerId, whitePlayerId, boardSize, komi);

        try {
            gameRepository.save(game);
            cacheService.cacheGame(game);

            GameStartedEvent event = new GameStartedEvent(
                    game.getGameId().id(),
                    Arrays.asList(blackPlayerId, whitePlayerId),
                    boardSize
            );
            eventPublisher.publishGameStarted(event);

            log.info("Go game created successfully: {}", game.getGameId().id());
            return game;

        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate game creation detected for game {}", game.getGameId().id());
            return gameRepository.findById(game.getGameId())
                    .orElseThrow(() -> new IllegalStateException("Failed to create or retrieve game", e));
        }
    }

    public GoGame createGame(GameId gameId, String blackPlayerId, String whitePlayerId, int boardSize, double komi) {
        log.info("Creating Go game with ID {}: black={}, white={}, size={}, komi={}",
                gameId.id(), blackPlayerId, whitePlayerId, boardSize, komi);

        if (gameRepository.exists(gameId)) {
            log.info("Game {} already exists, returning existing game", gameId.id());
            return findById(gameId);
        }

        GoGame game = GoGame.reconstruct(
                gameId,
                new Board(boardSize),
                StoneColor.BLACK,
                GameStatus.IN_PROGRESS,
                boardSize,
                komi,
                blackPlayerId,
                whitePlayerId,
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now(),
                null,
                0,
                new Board(boardSize).getBoardHash(),
                0,
                0
        );

        try {
            gameRepository.save(game);
            cacheService.cacheGame(game);

            GameStartedEvent event = new GameStartedEvent(
                    game.getGameId().id(),
                    Arrays.asList(blackPlayerId, whitePlayerId),
                    boardSize
            );
            eventPublisher.publishGameStarted(event);

            log.info("Go game created successfully with predefined ID: {}", game.getGameId().id());
            return game;

        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate game creation detected for game {}", gameId.id());
            return findById(gameId);
        }
    }

    public GoGame makeMove(GameId gameId, Position position, String playerId) {
        log.info("Making move: game={}, player={}, position=({},{})",
                gameId.id(), playerId, position.row(), position.col());

        GoGame game = findById(gameId);

        if (!game.isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }

        int capturesBefore = game.getCurrentPlayer() == StoneColor.BLACK
                ? game.getBlackCaptures()
                : game.getWhiteCaptures();

        game.makeMove(position, playerId);

        int capturesAfter = game.getCurrentPlayer().opposite() == StoneColor.BLACK
                ? game.getBlackCaptures()
                : game.getWhiteCaptures();
        int capturedStones = capturesAfter - capturesBefore;

        gameRepository.save(game);
        cacheService.cacheGame(game);

        MoveMadeEvent event = new MoveMadeEvent(
                gameId.id(),
                playerId,
                position.row(),
                position.col(),
                game.getPlayerColor(playerId).name(),
                capturedStones
        );
        eventPublisher.publishMoveMade(event);

        log.info("Move made successfully: game={}, captured={}", gameId.id(), capturedStones);
        return game;
    }

    public GoGame pass(GameId gameId, String playerId) {
        log.info("Player {} passing in game {}", playerId, gameId.id());

        GoGame game = findById(gameId);

        if (!game.isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }

        game.pass(playerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Pass recorded: game={}, consecutivePasses={}", gameId.id(), game.getConsecutivePasses());

        if (game.getStatus().isFinished()) {
            log.info("Game {} ended after consecutive passes", gameId.id());
        }

        return game;
    }

    public GoGame findById(GameId gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId.id()));
    }

    public boolean canPlayerJoin(GameId gameId, String playerId) {
        try {
            GoGame game = findById(gameId);
            return game.isPlayerInGame(playerId);
        } catch (GameNotFoundException e) {
            return false;
        }
    }
}
