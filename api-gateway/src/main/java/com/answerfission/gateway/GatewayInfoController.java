package com.answerfission.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET / would otherwise show Spring Whitelabel error — only /api/** routes exist on Gateway.
 */
@RestController
public class GatewayInfoController {

    @GetMapping("/")
    public Mono<Map<String, Object>> home() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", "Answer Fission API Gateway");
        body.put("status", "running");
        body.put("ui", "http://localhost:3000");
        body.put("eureka", "http://localhost:8761");
        body.put("health", "/actuator/health");
        body.put("hint", "REST APIs are under /api/** (e.g. GET /api/questions)");
        return Mono.just(body);
    }
}
