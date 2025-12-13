package be.kdg.ip3.go.messaging;

import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.service.GameRegistrationService;
import be.kdg.ip3.go.messaging.events.GameRegistrationConfirmedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RegistrationEventConsumer {
    private static final Logger logger = LoggerFactory.getLogger(RegistrationEventConsumer.class);
    
    private final GameRegistrationService gameRegistrationService;

    public RegistrationEventConsumer(GameRegistrationService gameRegistrationService) {
        this.gameRegistrationService = gameRegistrationService;
    }

    @RabbitListener(queues = RabbitMQConfig.REGISTRATION_RESPONSE_QUEUE)
    public void handleRegistrationConfirmed(GameRegistrationConfirmedEvent event) {
        logger.info("📥 Received registration confirmation: registrationId={}, gameId={}, message={}",
                event.getRegistrationId(), event.getGameId(), event.getMessage());
        
        gameRegistrationService.confirmRegistration(
                event.getRegistrationId(),
                GameId.of(event.getGameId())
        );
    }
}
