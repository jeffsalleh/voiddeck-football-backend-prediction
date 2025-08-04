package com.voiddeckfootball.footballprediction.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@DisplayName("PredictionRepository Integration Tests")
class PredictionRepositoryTest {

    @Test
    @DisplayName("Repository context loads successfully")
    void contextLoads() {
        // This test ensures that the repository context loads without errors
        assertTrue(true);
    }
}