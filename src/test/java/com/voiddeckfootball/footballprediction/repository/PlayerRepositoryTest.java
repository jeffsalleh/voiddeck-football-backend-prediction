package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.util.TestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@EnableJpaAuditing
@DisplayName("PlayerRepository Integration Tests")
class PlayerRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PlayerRepository playerRepository;

    private Player testPlayer;

    @BeforeEach
    void setUp() {
        testPlayer = TestDataBuilder.player()
            .username("testuser")
            .email("test@example.com")
            .build();
    }

    @Test
    @DisplayName("Should save and find player by username")
    void findByUsername_ExistingPlayer_ReturnsPlayer() {
        // Given
        entityManager.persistAndFlush(testPlayer);

        // When
        Optional<Player> found = playerRepository.findByUsername("testuser");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("testuser");
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Should return empty when player not found")
    void findByUsername_NonExistingPlayer_ReturnsEmpty() {
        // When
        Optional<Player> found = playerRepository.findByUsername("nonexistent");

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should check if username exists")
    void existsByUsername_ExistingPlayer_ReturnsTrue() {
        // Given
        entityManager.persistAndFlush(testPlayer);

        // When
        boolean exists = playerRepository.existsByUsername("testuser");

        // Then
        assertThat(exists).isTrue();
    }
}