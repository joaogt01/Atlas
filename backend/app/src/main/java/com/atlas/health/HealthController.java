package com.atlas.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expõe a rota de saúde usada pelo fluxo de deploy e pelo hello world.
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("UP", "atlas");
    }

    public record HealthResponse(String status, String service) {
    }
}
