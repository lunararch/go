package be.kdg.ip3.go.messaging;

import be.kdg.ip3.go.messaging.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class GameEventPublisher {
    
    private static final Logger log = LoggerFactory.getLogger(GameEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public GameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishGameStarted(GameStartedEvent event) {
        log.info("Publishing GameStartedEvent for game instance {} (platform gameId: {})",
                event.getGameInstanceId(), event.getGameId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_GAME_STARTED,
                event
        );
    }

    public void publishMoveMade(MoveMadeEvent event) {
        log.info("Publishing MoveMadeEvent for game {}", event.getGameId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_MOVE_MADE,
                event
        );
    }

    public void publishPassMade(PassMadeEvent event) {
        log.info("Publishing PassMadeEvent for game {} (consecutivePasses={}, scoringPhase={})",
                event.getGameId(), event.getConsecutivePasses(), event.isGameEnteredScoringPhase());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_PASS_MADE,
                event
        );
    }

    public void publishGameEnded(GameEndedMessage event) {
        log.info("Publishing GameEndedMessage for gameInstance {} - winner: {}, endReason: {}",
                event.getGameInstanceId(), event.getWinnerId(), event.getEndReason());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_GAME_ENDED,
                event
        );
    }

    public void publishGameRegistered(GameRegisteredMessage message) {
        log.info("Publishing GameRegisteredMessage with registration ID: {}", message.getRegistrationId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_GAME_REGISTERED,
                message
        );
    }

    public void publishAchievementAcquired(AchievementAcquiredEvent event) {
        log.info("🏆 Publishing AchievementAcquiredEvent: player={}, achievement={}, game={}",
                event.getPlayerId(), event.getAchievementId(), event.getGameId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_ACHIEVEMENT_ACQUIRED,
                event
        );
        log.debug("AchievementAcquiredEvent published successfully");
    }
}
