package com.agenda_flow.auth_service.service;

import com.agenda_flow.auth_service.domain.Role;
import com.agenda_flow.auth_service.domain.User;
import com.agenda_flow.auth_service.dto.LoginRequest;
import com.agenda_flow.auth_service.dto.RegisterRequest;
import com.agenda_flow.auth_service.dto.UserMeResponse;
import com.agenda_flow.auth_service.event.UserEventProducer;
import com.agenda_flow.auth_service.event.UserRegisteredEvent;
import com.agenda_flow.auth_service.repository.UserRepository;
import com.agenda_flow.auth_service.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserEventProducer userEventProducer;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService, UserEventProducer userEventProducer) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userEventProducer = userEventProducer;
    }

    public String register(RegisterRequest request) {

        if (repository.existsByEmail(request.email())) {
            throw new RuntimeException("Email já cadastrado");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        User savedUser = repository.save(user);

        UserRegisteredEvent event = new UserRegisteredEvent(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );

        userEventProducer.publishUserRegistered(event);

        return jwtService.generateToken(savedUser);
    }

    public String login(LoginRequest request) {

        User user = repository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Credenciais inválidas"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Credenciais inválidas");
        }

        return jwtService.generateToken(user);
    }

    public boolean validateToken(String token) {
        return jwtService.isTokenValid(token);
    }

    public UserMeResponse me() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        return new UserMeResponse(
                authentication.getName(),
                authentication.getAuthorities().iterator().next().getAuthority()
        );
    }
}
