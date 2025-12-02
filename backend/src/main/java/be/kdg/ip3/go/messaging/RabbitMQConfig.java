package be.kdg.ip3.go.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String GAME_EVENTS_EXCHANGE = "game.events.topic";
    
    public static final String GO_EXCHANGE = "go.exchange";
    
    public static final String GAME_STARTED_QUEUE = "go.game.started";
    public static final String MOVE_MADE_QUEUE = "go.move.made";
    public static final String PASS_MADE_QUEUE = "go.pass.made";
    public static final String GAME_ENDED_QUEUE = "go.game.ended";

    public static final String ROUTING_KEY_GAME_STARTED = "game.go.game_started";
    public static final String ROUTING_KEY_MOVE_MADE = "game.go.move_made";
    public static final String ROUTING_KEY_PASS_MADE = "game.go.pass_made";
    public static final String ROUTING_KEY_GAME_ENDED = "game.go.game_ended";

    public static final String GAME_STARTED_ROUTING_KEY = "go.game.started";
    public static final String MOVE_MADE_ROUTING_KEY = "go.move.made";
    public static final String PASS_MADE_ROUTING_KEY = "go.pass.made";
    public static final String GAME_ENDED_ROUTING_KEY = "go.game.ended";

    @Bean
    public TopicExchange gameEventsExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange goExchange() {
        return new TopicExchange(GO_EXCHANGE);
    }

    @Bean
    public Queue gameStartedQueue() {
        return new Queue(GAME_STARTED_QUEUE, true);
    }

    @Bean
    public Queue moveMadeQueue() {
        return new Queue(MOVE_MADE_QUEUE, true);
    }

    @Bean
    public Queue passMadeQueue() {
        return new Queue(PASS_MADE_QUEUE, true);
    }

    @Bean
    public Queue gameEndedQueue() {
        return new Queue(GAME_ENDED_QUEUE, true);
    }

    @Bean
    public Binding gameStartedBinding(Queue gameStartedQueue, TopicExchange goExchange) {
        return BindingBuilder.bind(gameStartedQueue).to(goExchange).with(GAME_STARTED_ROUTING_KEY);
    }

    @Bean
    public Binding moveMadeBinding(Queue moveMadeQueue, TopicExchange goExchange) {
        return BindingBuilder.bind(moveMadeQueue).to(goExchange).with(MOVE_MADE_ROUTING_KEY);
    }

    @Bean
    public Binding passMadeBinding(Queue passMadeQueue, TopicExchange goExchange) {
        return BindingBuilder.bind(passMadeQueue).to(goExchange).with(PASS_MADE_ROUTING_KEY);
    }

    @Bean
    public Binding gameEndedBinding(Queue gameEndedQueue, TopicExchange goExchange) {
        return BindingBuilder.bind(gameEndedQueue).to(goExchange).with(GAME_ENDED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
