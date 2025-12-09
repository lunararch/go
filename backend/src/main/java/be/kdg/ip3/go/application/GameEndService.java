package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.GameStatus;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.StoneColor;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameEndedEvent;
import be.kdg.ip3.go.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class GameEndService {

    private static final Logger log = LoggerFactory.getLogger(GameEndService.class);

    private final GameEventPublisher gameEventPublisher;

    public GameEndService(GameEventPublisher gameEventPublisher) {
        this.gameEventPublisher = gameEventPublisher;
    }

    public void handleGameFinished(GoGame game, ScoringResult scoringResult) {
        GameStatus status = game.getStatus();
        
        if (!status.isFinished()) {
            log.warn("Game {} is not finished yet, status: {}", game.getGameId().id(), status);
            return;
        }

        log.info("Processing game end for game {}: status={}", game.getGameId().id(), status);
        
        GameEndedEvent event = createGameEndedEvent(game, scoringResult);
        gameEventPublisher.publishGameEnded(event);
        
        log.info("Published GameEndedEvent for game {}: winner={}, result={}", 
                game.getGameId().id(), event.winnerId(), event.result());
    }

    public void handleResignation(GoGame game, ProfileId resigningPlayerId) {
        log.info("Processing resignation for game {}: resigning player={}", 
                game.getGameId().id(), resigningPlayerId);

        ProfileId winnerId = game.getBlackPlayerId().equals(resigningPlayerId)
                ? game.getWhitePlayerId() 
                : game.getBlackPlayerId();
        
        GameEndedEvent event = GameEndedEvent.resignation(
                game.getGameId().id(),
                winnerId.id(),
                resigningPlayerId.id()
        );
        
        gameEventPublisher.publishGameEnded(event);
        
        log.info("Published resignation GameEndedEvent for game {}: winner={}", 
                game.getGameId().id(), winnerId);
    }

    private GameEndedEvent createGameEndedEvent(GoGame game, ScoringResult scoringResult) {
        GameStatus status = game.getStatus();
        String gameId = game.getGameId().id();
        
        if (status == GameStatus.RESIGNED) {
            String loserId = game.getCurrentPlayer() == StoneColor.BLACK
                    ? game.getBlackPlayerId().id()
                    : game.getWhitePlayerId().id();
            String winnerId = game.getCurrentPlayer() == StoneColor.BLACK
                    ? game.getWhitePlayerId().id()
                    : game.getBlackPlayerId().id();
            return GameEndedEvent.resignation(gameId, winnerId, loserId);
        }
        
        if (status == GameStatus.DRAW) {
            return GameEndedEvent.draw(
                    gameId,
                    game.getBlackPlayerId().id(),
                    game.getWhitePlayerId().id(),
                    scoringResult.blackScore(),
                    scoringResult.whiteScore()
            );
        }
        
        boolean blackWon = status == GameStatus.BLACK_WON;
        String winnerId = blackWon ? game.getBlackPlayerId().id() : game.getWhitePlayerId().id();
        String loserId = blackWon ? game.getWhitePlayerId().id() : game.getBlackPlayerId().id();
        double winnerScore = blackWon ? scoringResult.blackScore() : scoringResult.whiteScore();
        double loserScore = blackWon ? scoringResult.whiteScore() : scoringResult.blackScore();
        
        return GameEndedEvent.win(gameId, winnerId, loserId, winnerScore, loserScore);
    }
}
