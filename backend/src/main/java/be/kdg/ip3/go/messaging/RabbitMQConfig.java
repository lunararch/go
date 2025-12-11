package be.kdg.ip3.go.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String GAME_EVENTS_EXCHANGE = "game.events.topic";

    public static final String ROUTING_KEY_GAME_STARTED = "game.go.game_started";
    public static final String ROUTING_KEY_MOVE_MADE = "game.go.move_made";
    public static final String ROUTING_KEY_PASS_MADE = "game.go.pass_made";
    public static final String ROUTING_KEY_GAME_ENDED = "game.go.game_ended";
    public static final String ROUTING_KEY_ACHIEVEMENT_ACQUIRED = "game.go.achievement_acquired";
    public static final String ROUTING_KEY_GAME_REGISTERED = "game.registered";
    public static final String ROUTING_KEY_REGISTRATION_CONFIRMED = "game.go.registration_confirmed";
    public static final String REGISTRATION_RESPONSE_QUEUE = "go.registration.response";

    @Bean
    public TopicExchange gameEventsExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public org.springframework.amqp.core.Queue registrationResponseQueue() {
        return new org.springframework.amqp.core.Queue(REGISTRATION_RESPONSE_QUEUE, true);
    }

    @Bean
    public org.springframework.amqp.core.Binding registrationResponseBinding(
            org.springframework.amqp.core.Queue registrationResponseQueue,
            TopicExchange gameEventsExchange) {
        return org.springframework.amqp.core.BindingBuilder
                .bind(registrationResponseQueue)
                .to(gameEventsExchange)
                .with(ROUTING_KEY_REGISTRATION_CONFIRMED);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);

        // Configure to include type information for polymorphic deserialization
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("be.kdg.ip3.*");

        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }

    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }
}
