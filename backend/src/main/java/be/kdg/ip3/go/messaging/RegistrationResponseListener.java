package be.kdg.ip3.go.messaging;

import be.kdg.ip3.go.messaging.events.GameRegistrationConfirmedEvent;
import be.kdg.ip3.go.service.GameRegistrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RegistrationResponseListener {
    private static final Logger log = LoggerFactory.getLogger(RegistrationResponseListener.class);

    private final GameRegistrationService registrationService;

    public RegistrationResponseListener(GameRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @RabbitListener(queues = "go.registration.response")
    public void handleRegistrationConfirmation(GameRegistrationConfirmedEvent event) {
        log.info("Received registration confirmation: registrationId={}, status={}, gameId={}, message={}",
                event.registrationId(), event.status(), event.gameId(), event.message());

        if ("SUCCESS".equals(event.status())) {
            registrationService.confirmRegistration(event.registrationId(), event.gameId());
        } else {
            log.error("Registration failed: {}", event.message());
            registrationService.markAsUnregistered();
        }
    }
}
