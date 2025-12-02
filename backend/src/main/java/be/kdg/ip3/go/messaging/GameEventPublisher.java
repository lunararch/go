package be.kdg.ip3.go.messaging;

import be.kdg.ip3.go.messaging.events.GameEndedEvent;
import be.kdg.ip3.go.messaging.events.GameStartedEvent;
import be.kdg.ip3.go.messaging.events.MoveMadeEvent;
import be.kdg.ip3.go.messaging.events.PassMadeEvent;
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
        log.info("Publishing GameStartedEvent for game {}", event.gameId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_GAME_STARTED,
                event
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GO_EXCHANGE,
                RabbitMQConfig.GAME_STARTED_ROUTING_KEY,
                event
        );
    }

    public void publishMoveMade(MoveMadeEvent event) {
        log.info("Publishing MoveMadeEvent for game {}", event.gameId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_MOVE_MADE,
                event
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GO_EXCHANGE,
                RabbitMQConfig.MOVE_MADE_ROUTING_KEY,
                event
        );
    }

    public void publishPassMade(PassMadeEvent event) {
        log.info("Publishing PassMadeEvent for game {} (consecutivePasses={}, scoringPhase={})", 
                event.gameId(), event.consecutivePasses(), event.gameEnteredScoringPhase());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_PASS_MADE,
                event
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GO_EXCHANGE,
                RabbitMQConfig.PASS_MADE_ROUTING_KEY,
                event
        );
    }

    public void publishGameEnded(GameEndedEvent event) {
        log.info("Publishing GameEndedEvent for game {} - winner: {}, result: {}", 
                event.gameId(), event.winnerId(), event.result());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GAME_EVENTS_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_GAME_ENDED,
                event
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.GO_EXCHANGE,
                RabbitMQConfig.GAME_ENDED_ROUTING_KEY,
                event
        );
    }
}
