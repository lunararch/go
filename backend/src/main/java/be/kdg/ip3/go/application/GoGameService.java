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
import be.kdg.ip3.go.service.GameRegistrationService;
import be.kdg.ip3.go.shared.ProfileId;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class GoGameService {

    private static final Logger log = LoggerFactory.getLogger(GoGameService.class);

    private final GoGameRepository gameRepository;
    private final GameCacheService cacheService;
    private final GameEventPublisher eventPublisher;
    private final GameEndService gameEndService;
    private final GameRegistrationService registrationService;
    private final GoAchievementService achievementService;
    private final ChineseScoring chineseScoring;

    public GoGameService(GoGameRepository gameRepository,
                         GameCacheService cacheService,
                         GameEventPublisher eventPublisher,
                         GameEndService gameEndService,
                         GameRegistrationService registrationService,
                         GoAchievementService achievementService) {
        this.gameRepository = gameRepository;
        this.cacheService = cacheService;
        this.eventPublisher = eventPublisher;
        this.gameEndService = gameEndService;
        this.registrationService = registrationService;
        this.achievementService = achievementService;
        this.chineseScoring = new ChineseScoring();
    }

    public GoGame createGame(GameId gameId, ProfileId blackPlayerId, ProfileId whitePlayerId, int boardSize, double komi, int timeControlMinutes) {
        log.info("Creating Go game id={}, black={}, white={}, size={}, komi={}, timeControl={}min",
                gameId, blackPlayerId, whitePlayerId, boardSize, komi, timeControlMinutes);

        GoGame game = new GoGame(gameId, blackPlayerId, whitePlayerId, boardSize, komi, timeControlMinutes);

        try {
            gameRepository.save(game);
            cacheService.cacheGame(game);

            GameId platformGameId = registrationService.getPlatformGameId();
            if (platformGameId == null) {
                log.warn("Platform game ID not available yet. Game may not be properly tracked by platform.");
                platformGameId = GameId.of("go");
            }

            GameStartedEvent event = new GameStartedEvent(
                    game.getGameId().id(),
                    platformGameId.id(),
                    blackPlayerId.id(),
                    whitePlayerId.id()
            );
            eventPublisher.publishGameStarted(event);

            log.info("Go game created successfully with ID: {} (Platform GameID: {})", game.getGameId().id(), platformGameId);
            return game;

        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate game creation detected for game {}", game.getGameId());
            return findById(game.getGameId());
        }
    }

    public GoGame makeMove(GameId gameId, Position position) {
        log.info("Making move: game={}, position=({},{})",
                gameId.id(), position.row(), position.col());

        GoGame game = findById(gameId);

        StoneColor currentColor = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentColor == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();

        int capturesBefore = currentColor == StoneColor.BLACK
                ? game.getBlackCaptures()
                : game.getWhiteCaptures();

        game.makeMove(position, currentPlayerId);

        int capturesAfter = game.getCurrentPlayer().opposite() == StoneColor.BLACK
                ? game.getBlackCaptures()
                : game.getWhiteCaptures();
        int capturedStones = capturesAfter - capturesBefore;

        gameRepository.save(game);
        cacheService.cacheGame(game);

        // Check for achievements after move
        achievementService.checkAfterStonePlacement(game, currentPlayerId, position.row(), position.col(), capturedStones);

        MoveMadeEvent event = new MoveMadeEvent(
                gameId.id(),
                currentPlayerId.id(),
                position.row(),
                position.col(),
                game.getPlayerColor(currentPlayerId).name(),
                capturedStones
        );
        eventPublisher.publishMoveMade(event);

        log.info("Move made successfully: game={}, captured={}", gameId.id(), capturedStones);
        return game;
    }

    public GoGame pass(GameId gameId) {
        log.info("Player passing in game {}", gameId.id());

        GoGame game = findById(gameId);

        StoneColor currentColor = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentColor == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();
        String playerColor = currentColor.name();

        game.pass(currentPlayerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        // Check for achievements after pass
        achievementService.checkAfterPass(game, currentPlayerId);

        boolean enteredScoringPhase = game.getStatus().isInScoringPhase();
        
        PassMadeEvent passEvent = new PassMadeEvent(
                gameId.id(),
                currentPlayerId.id(),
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

    public GoGame resumeGame(GameId gameId) {
        log.info("Requesting to resume game {}", gameId.id());

        GoGame game = findById(gameId);

        StoneColor currentColor = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentColor == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();

        game.resumeGame(currentPlayerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Game {} resumed from scoring phase", gameId.id());

        return game;
    }

    public GoGame toggleDeadStone(GameId gameId, int row, int col) {
        log.info("Toggling dead stone at ({},{}) in game {}", row, col, gameId.id());

        GoGame game = findById(gameId);

        StoneColor currentColor = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentColor == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();

        Position position = Position.of(row, col);
        game.toggleDeadStone(position, currentPlayerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Dead stone toggled at ({},{}) in game {}", row, col, gameId.id());

        return game;
    }

    public GoGame confirmDeadStones(GameId gameId) {
        log.info("Confirming dead stones in game {}", gameId.id());

        GoGame game = findById(gameId);

        StoneColor currentColor = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentColor == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();

        game.confirmDeadStones(currentPlayerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        log.info("Player {} confirmed dead stones in game {}", currentPlayerId, gameId.id());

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

    public GoGame resign(GameId gameId) {
        log.info("Resigning from game {}", gameId.id());

        GoGame game = findById(gameId);

        if (game.getStatus().isFinished()) {
            throw new IllegalStateException("Game is already finished");
        }

        StoneColor currentColor = game.getCurrentPlayer();
        ProfileId currentPlayerId = currentColor == StoneColor.BLACK
                ? game.getBlackPlayerId()
                : game.getWhitePlayerId();

        game.resign(currentPlayerId);

        gameRepository.save(game);
        cacheService.cacheGame(game);

        gameEndService.handleResignation(game, currentPlayerId);

        log.info("Player {} resigned from game {}. Game status: {}",
                currentPlayerId, gameId.id(), game.getStatus());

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

    public boolean canPlayerJoin(GameId gameId, ProfileId playerId) {
        try {
            GoGame game = findById(gameId);
            return game.isPlayerInGame(playerId);
        } catch (GameNotFoundException e) {
            return false;
        }
    }
}
