package com.voiddeckfootball.footballprediction.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@DisplayName("PredictionController Integration Tests")
class PredictionControllerIntegrationTest {

    @Test
    @DisplayName("Context loads successfully")
    void contextLoads() {
        // This test ensures that the Spring context loads without errors
        assertTrue(true);
    }
}