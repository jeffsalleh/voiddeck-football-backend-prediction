package com.voiddeckfootball.footballprediction.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@DisplayName("Security Configuration Integration Tests")
class SecurityConfigurationTest {

    @Test
    @DisplayName("Security context loads successfully")
    void contextLoads() {
        // This test ensures that the Spring context loads without errors
        assertTrue(true);
    }
}