package com.atlas.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login demonstrativo da Fase 0.
 *
 * <p>Não cria sessão nem persiste dados. A autenticação real substitui este controller
 * na Fase 2.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return new LoginResponse(true, new DemoUser("Usuário de demonstração", request.email()));
    }

    public record LoginRequest(
            @NotBlank(message = "informe o e-mail")
            @Email(message = "informe um e-mail válido")
            String email,
            @NotBlank(message = "informe a senha")
            String password) {
    }

    public record LoginResponse(boolean authenticated, DemoUser user) {
    }

    public record DemoUser(String name, String email) {
    }
}
