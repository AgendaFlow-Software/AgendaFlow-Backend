package com.agenda_flow.auth_service.event;

import com.agenda_flow.auth_service.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class UserEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(UserEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public UserEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserRegistered(UserRegisteredEvent event) {

        log.info(
                "Publicando UserRegisteredEvent | exchange={} | routingKey={} | userId={} | email={}",
                RabbitConfig.EXCHANGE,
                RabbitConfig.ROUTING_KEY,
                event.userId(),
                event.email()
        );

        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                RabbitConfig.ROUTING_KEY,
                event
        );
    }
}
