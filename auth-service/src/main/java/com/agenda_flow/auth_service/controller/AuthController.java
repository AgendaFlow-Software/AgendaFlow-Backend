package com.agenda_flow.auth_service.controller;

import com.agenda_flow.auth_service.dto.*;
import com.agenda_flow.auth_service.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@RequestBody @Valid RegisterRequest request) {
        String token = service.register(request);
        return new AuthResponse(token);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        String token = service.login(request);
        return new AuthResponse(token);
    }

    @GetMapping("/validate")
    public TokenValidationResponse validate(
            @RequestHeader("Authorization") String authorization
    ) {
        String token = authorization.replace("Bearer ", "");

        boolean valid = service.validateToken(token);

        if (!valid) {
            return new TokenValidationResponse(false, null, null);
        }

        return new TokenValidationResponse(
                true,
                service.me().email(),
                service.me().role()
        );
    }

    @GetMapping("/me")
    public UserMeResponse me() {
        return service.me();
    }
}