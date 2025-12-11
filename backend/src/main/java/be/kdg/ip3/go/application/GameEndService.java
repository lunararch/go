package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.GameStatus;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.StoneColor;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameEndedMessage;
import be.kdg.ip3.go.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class GameEndService {

    private static final Logger log = LoggerFactory.getLogger(GameEndService.class);

    private final GameEventPublisher gameEventPublisher;
    private final GoAchievementService achievementService;

    public GameEndService(GameEventPublisher gameEventPublisher, GoAchievementService achievementService) {
        this.gameEventPublisher = gameEventPublisher;
        this.achievementService = achievementService;
    }

    public void handleGameFinished(GoGame game, ScoringResult scoringResult) {
        GameStatus status = game.getStatus();
        
        if (!status.isFinished()) {
            log.warn("Game {} is not finished yet, status: {}", game.getGameId().id(), status);
            return;
        }

        log.info("Processing game end for game {}: status={}", game.getGameId().id(), status);

        // Check achievements before publishing
        if (scoringResult != null) {
            ProfileId winnerId = scoringResult.blackScore() > scoringResult.whiteScore() 
                    ? game.getBlackPlayerId() 
                    : game.getWhitePlayerId();
            int winnerScore = (int) (scoringResult.blackScore() > scoringResult.whiteScore() 
                    ? scoringResult.blackScore() 
                    : scoringResult.whiteScore());
            int loserScore = (int) (scoringResult.blackScore() > scoringResult.whiteScore() 
                    ? scoringResult.whiteScore() 
                    : scoringResult.blackScore());
            
            achievementService.checkAtGameEnd(game, winnerId, winnerScore, loserScore);
        }

        GameEndedMessage event = createGameEndedMessage(game, scoringResult);
        gameEventPublisher.publishGameEnded(event);

        log.info("Published GameEndedMessage for game {}: winner={}, endReason={}",
                game.getGameId().id(), event.getWinnerId(), event.getEndReason());
    }

    public void handleResignation(GoGame game, ProfileId resigningPlayerId) {
        log.info("Processing resignation for game {}: resigning player={}", 
                game.getGameId().id(), resigningPlayerId);

        ProfileId winnerId = game.getBlackPlayerId().equals(resigningPlayerId)
                ? game.getWhitePlayerId() 
                : game.getBlackPlayerId();

        GameEndedMessage event = GameEndedMessage.resignation(
                game.getGameId().id(),
                winnerId.id(),
                resigningPlayerId.id()
        );
        
        gameEventPublisher.publishGameEnded(event);

        log.info("Published resignation GameEndedMessage for game {}: winner={}", 
                game.getGameId().id(), winnerId);
    }

    private GameEndedMessage createGameEndedMessage(GoGame game, ScoringResult scoringResult) {
        GameStatus status = game.getStatus();
        String gameInstanceId = game.getGameId().id();
        
        if (status == GameStatus.RESIGNED) {
            String loserId = game.getCurrentPlayer() == StoneColor.BLACK
                    ? game.getBlackPlayerId().id()
                    : game.getWhitePlayerId().id();
            String winnerId = game.getCurrentPlayer() == StoneColor.BLACK
                    ? game.getWhitePlayerId().id()
                    : game.getBlackPlayerId().id();
            return GameEndedMessage.resignation(gameInstanceId, winnerId, loserId);
        }
        
        if (status == GameStatus.DRAW) {
            return GameEndedMessage.draw(
                    gameInstanceId,
                    game.getBlackPlayerId().id(),
                    game.getWhitePlayerId().id()
            );
        }
        
        boolean blackWon = status == GameStatus.BLACK_WON;
        String winnerId = blackWon ? game.getBlackPlayerId().id() : game.getWhitePlayerId().id();
        String loserId = blackWon ? game.getWhitePlayerId().id() : game.getBlackPlayerId().id();

        return GameEndedMessage.win(gameInstanceId, winnerId, loserId);
    }
}
