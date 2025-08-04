package com.voiddeckfootball.footballprediction.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/public")
@Tag(name = "Public", description = "Public endpoints that don't require authentication")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Health check",
               description = "Returns the health status of the application")
    @ApiResponse(responseCode = "200", description = "Application is healthy")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = Map.of(
            "status", "UP",
            "timestamp", LocalDateTime.now(),
            "service", "Football Prediction API",
            "version", "1.0.0"
        );
        return ResponseEntity.ok(health);
    }

    @GetMapping("/info")
    @Operation(summary = "Application information",
               description = "Returns basic information about the application")
    @ApiResponse(responseCode = "200", description = "Application information")
    public ResponseEntity<Map<String, Object>> applicationInfo() {
        Map<String, Object> info = Map.of(
            "name", "Football Prediction Backend",
            "description", "REST API for football prediction game",
            "version", "1.0.0",
            "framework", "Spring Boot 3.4.1",
            "java", "OpenJDK 23",
            "documentation", "/swagger-ui/index.html"
        );
        return ResponseEntity.ok(info);
    }
}