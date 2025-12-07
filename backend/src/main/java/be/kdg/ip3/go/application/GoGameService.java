package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.domain.scoring.ChineseScoring;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import be.kdg.ip3.go.exceptions.GameNotFoundException;
import be.kdg.ip3.go.infrastructure.cache.GameCacheService;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameStartedEvent;
import be.kdg.ip3.go.messaging.events.MoveMadeEvent;
import be.kdg.ip3.go.messaging.events.PassMadeEvent;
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
    private final GameEndService gameEndService;
    private final ChineseScoring chineseScoring;

    public GoGameService(GoGameRepository gameRepository,
                         GameCacheService cacheService,
                         GameEventPublisher eventPublisher,
                         GameEndService gameEndService) {
        this.gameRepository = gameRepository;
        this.cacheService = cacheService;
        this.eventPublisher = eventPublisher;
        this.gameEndService = gameEndService;
        this.chineseScoring = new ChineseScoring();
    }

    public GoGame createGame(String blackPlayerId, String whitePlayerId, int boardSize, double komi) {
        return createGame(blackPlayerId, whitePlayerId, boardSize, komi, 10);
    }

    public GoGame createGame(String blackPlayerId, String whitePlayerId, int boardSize, double komi, int timeControlMinutes) {
        log.info("Creating new Go game: black={}, white={}, size={}, komi={}, timeControl={}min",
                blackPlayerId, whitePlayerId, boardSize, komi, timeControlMinutes);

        GoGame game = new GoGame(blackPlayerId, whitePlayerId, boardSize, komi, timeControlMinutes);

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
        return createGame(gameId, blackPlayerId, whitePlayerId, boardSize, komi, 10);
    }

    public GoGame createGame(GameId gameId, String blackPlayerId, String whitePlayerId, int boardSize, double komi, int timeControlMinutes) {
        log.info("Creating Go game with ID {}: black={}, white={}, size={}, komi={}, timeControl={}min",
                gameId.id(), blackPlayerId, whitePlayerId, boardSize, komi, timeControlMinutes);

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
                timeControlMinutes,
                blackPlayerId,
                whitePlayerId,
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now(),
                null,
                0,
                new Board(boardSize).getBoardHash(),
                0,
                0,
                new DeadStones(),
                false,
                false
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

        StoneColor color = game.getPlayerColor(playerId);
        if (color == null) {
            log.error("Player {} is in game {} but getPlayerColor returned null. Black={}, White={}", 
                    playerId, gameId.id(), game.getBlackPlayerId(), game.getWhitePlayerId());
            throw new IllegalStateException("Unable to determine player color");
        }
        String playerColor = color.name();
        
        game.pass(playerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        boolean enteredScoringPhase = game.getStatus().isInScoringPhase();
        
        PassMadeEvent passEvent = new PassMadeEvent(
                gameId.id(),
                playerId,
                playerColor,
                game.getConsecutivePasses(),
                enteredScoringPhase
        );
        eventPublisher.publishPassMade(passEvent);

        log.info("Pass recorded: game={}, consecutivePasses={}", gameId.id(), game.getConsecutivePasses());

        if (enteredScoringPhase) {
            log.info("Game {} entered scoring phase after consecutive passes", gameId.id());
        }

        return game;
    }

    public GoGame resumeGame(GameId gameId, String playerId) {
        log.info("Player {} requesting to resume game {}", playerId, gameId.id());

        GoGame game = findById(gameId);

        if (!game.isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }

        game.resumeGame(playerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Game {} resumed from scoring phase", gameId.id());

        return game;
    }

    public GoGame toggleDeadStone(GameId gameId, int row, int col, String playerId) {
        log.info("Player {} toggling dead stone at ({},{}) in game {}", playerId, row, col, gameId.id());

        GoGame game = findById(gameId);

        if (!game.isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }

        Position position = Position.of(row, col);
        game.toggleDeadStone(position, playerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Dead stone toggled at ({},{}) in game {}", row, col, gameId.id());

        return game;
    }

    public GoGame confirmDeadStones(GameId gameId, String playerId) {
        log.info("Player {} confirming dead stones in game {}", playerId, gameId.id());

        GoGame game = findById(gameId);

        if (!game.isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }

        game.confirmDeadStones(playerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Player {} confirmed dead stones in game {}", playerId, gameId.id());

        if (game.areBothPlayersReady()) {
            log.info("Both players confirmed dead stones in game {}. Calculating final score.", gameId.id());
            ScoringResult result = calculateScore(gameId);
            
            if (result.winner() == StoneColor.BLACK) {
                game.finalizeGame(GameStatus.BLACK_WON);
            } else if (result.winner() == StoneColor.WHITE) {
                game.finalizeGame(GameStatus.WHITE_WON);
            } else {
                game.finalizeGame(GameStatus.DRAW);
            }
            
            gameRepository.save(game);
            cacheService.cacheGame(game);
            
            gameEndService.handleGameFinished(game, result);
            
            log.info("Game {} finalized. Winner: {}, Score: Black {} - White {}", 
                    gameId.id(), result.winner(), result.blackScore(), result.whiteScore());
        }

        return game;
    }

    public GoGame resign(GameId gameId, String playerId) {
        log.info("Player {} resigning from game {}", playerId, gameId.id());

        GoGame game = findById(gameId);

        if (!game.isPlayerInGame(playerId)) {
            throw new IllegalStateException("Player is not part of this game");
        }

        if (game.getStatus().isFinished()) {
            throw new IllegalStateException("Game is already finished");
        }

        game.resign(playerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        gameEndService.handleResignation(game, playerId);

        log.info("Player {} resigned from game {}. Game status: {}", 
                playerId, gameId.id(), game.getStatus());

        return game;
    }

    public ScoringResult calculateScore(GameId gameId) {
        GoGame game = findById(gameId);
        
        log.info("Calculating Chinese score for game {}", gameId.id());
        
        ScoringResult result = chineseScoring.calculate(
                game.getBoard(),
                game.getDeadStones(),
                game.getKomi()
        );
        
        log.info("Score calculated for game {}: Black={}, White={}, Winner={}", 
                gameId.id(), result.blackScore(), result.whiteScore(), result.winner());
        
        return result;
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
