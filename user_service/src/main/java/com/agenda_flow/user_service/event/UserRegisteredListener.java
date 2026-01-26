package com.agenda_flow.user_service.event;

import com.agenda_flow.user_service.config.RabbitConfig;
import com.agenda_flow.user_service.domain.User;
import com.agenda_flow.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserRegisteredListener {

    private static final Logger log =
            LoggerFactory.getLogger(UserRegisteredListener.class);

    private final UserRepository repository;

    public UserRegisteredListener(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional
    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void handle(UserRegisteredEvent event) {

        log.info(
                "Processando UserRegisteredEvent | userId={} | email={}",
                event.userId(),
                event.email()
        );

        if (repository.existsByEmail(event.email())) {
            log.warn(
                    "Usuário já existe com email={}, ignorando evento",
                    event.email()
            );
            return;
        }

        User user = new User();
        user.setId(event.userId());
        user.setName(event.name());
        user.setEmail(event.email());
        user.setRole(event.role());

        repository.save(user);

        log.info("Usuário criado com sucesso | id={}", event.userId());
    }
}
