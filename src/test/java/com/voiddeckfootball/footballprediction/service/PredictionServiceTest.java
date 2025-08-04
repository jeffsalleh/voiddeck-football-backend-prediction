package com.voiddeckfootball.footballprediction.service;

import com.voiddeckfootball.footballprediction.dto.PredictionRequest;
import com.voiddeckfootball.footballprediction.dto.PredictionResponse;
import com.voiddeckfootball.footballprediction.entity.Game;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.entity.Prediction;
import com.voiddeckfootball.footballprediction.repository.GameRepository;
import com.voiddeckfootball.footballprediction.repository.PlayerRepository;
import com.voiddeckfootball.footballprediction.repository.PredictionRepository;
import com.voiddeckfootball.footballprediction.util.TestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PredictionService Tests")
class PredictionServiceTest {

    @Mock
    private PredictionRepository predictionRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PredictionService predictionService;

    private Player testPlayer;
    private Game testGame;
    private Prediction testPrediction;
    private PredictionRequest predictionRequest;

    @BeforeEach
    void setUp() {
        testPlayer = TestDataBuilder.player()
            .username("testuser")
            .build();
        testPlayer.setId(1L);

        testGame = TestDataBuilder.game()
            .homeTeam(TestDataBuilder.team().name("Home Team").build())
            .awayTeam(TestDataBuilder.team().name("Away Team").build())
            .gameweek(TestDataBuilder.gameweek().build())
            .scheduled()
            .build();
        testGame.setId(1L);
        testGame.setKickoffTime(LocalDateTime.now().plusHours(3)); // 3 hours from now

        testPrediction = TestDataBuilder.prediction()
            .player(testPlayer)
            .game(testGame)
            .scores(2, 1)
            .build();
        testPrediction.setId(1L);

        predictionRequest = new PredictionRequest(1L, 2, 1);
    }

    @Test
    @DisplayName("Should submit new prediction successfully")
    void submitPrediction_NewPrediction_Success() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
        when(predictionRepository.findByPlayerAndGame(testPlayer, testGame)).thenReturn(Optional.empty());
        when(predictionRepository.save(any(Prediction.class))).thenReturn(testPrediction);

        // When
        PredictionResponse response = predictionService.submitPrediction(predictionRequest, "testuser");

        // Then
        assertNotNull(response);
        assertEquals(1L, response.predictionId());
        assertEquals(2, response.predictedHomeScore());
        assertEquals(1, response.predictedAwayScore());
        assertEquals("Home Team", response.homeTeam());
        assertEquals("Away Team", response.awayTeam());

        verify(playerRepository).findByUsername("testuser");
        verify(gameRepository).findById(1L);
        verify(predictionRepository).findByPlayerAndGame(testPlayer, testGame);
        verify(predictionRepository).save(any(Prediction.class));
    }

    @Test
    @DisplayName("Should update existing prediction successfully")
    void submitPrediction_UpdateExisting_Success() {
        // Given
        Prediction existingPrediction = TestDataBuilder.prediction()
            .player(testPlayer)
            .game(testGame)
            .scores(1, 0)
            .build();
        existingPrediction.setId(1L);

        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
        when(predictionRepository.findByPlayerAndGame(testPlayer, testGame))
            .thenReturn(Optional.of(existingPrediction));
        when(predictionRepository.save(any(Prediction.class))).thenReturn(existingPrediction);

        // When
        PredictionResponse response = predictionService.submitPrediction(predictionRequest, "testuser");

        // Then
        assertNotNull(response);
        assertEquals(2, existingPrediction.getPredictedHomeScore());
        assertEquals(1, existingPrediction.getPredictedAwayScore());

        verify(predictionRepository).save(existingPrediction);
    }

    @Test
    @DisplayName("Should throw exception when player not found")
    void submitPrediction_PlayerNotFound_ThrowsException() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> predictionService.submitPrediction(predictionRequest, "testuser"));
        assertEquals("Player not found: testuser", exception.getMessage());

        verify(playerRepository).findByUsername("testuser");
        verifyNoInteractions(gameRepository, predictionRepository);
    }

    @Test
    @DisplayName("Should throw exception when game not found")
    void submitPrediction_GameNotFound_ThrowsException() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> predictionService.submitPrediction(predictionRequest, "testuser"));
        assertEquals("Game not found with ID: 1", exception.getMessage());

        verify(playerRepository).findByUsername("testuser");
        verify(gameRepository).findById(1L);
        verifyNoInteractions(predictionRepository);
    }

    @Test
    @DisplayName("Should throw exception when prediction deadline has passed")
    void submitPrediction_DeadlinePassed_ThrowsException() {
        // Given
        testGame.setKickoffTime(LocalDateTime.now().minusHours(1)); // 1 hour ago
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> predictionService.submitPrediction(predictionRequest, "testuser"));
        assertEquals("Prediction deadline has passed or game is not scheduled", exception.getMessage());

        verify(playerRepository).findByUsername("testuser");
        verify(gameRepository).findById(1L);
        verifyNoInteractions(predictionRepository);
    }

    @Test
    @DisplayName("Should throw exception when game is not scheduled")
    void submitPrediction_GameNotScheduled_ThrowsException() {
        // Given
        testGame.setStatus(Game.GameStatus.FINISHED);
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> predictionService.submitPrediction(predictionRequest, "testuser"));
        assertEquals("Prediction deadline has passed or game is not scheduled", exception.getMessage());
    }

    @Test
    @DisplayName("Should get player predictions successfully")
    void getPlayerPredictions_ReturnsCorrectData() {
        // Given
        List<Prediction> predictions = List.of(testPrediction);
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(predictionRepository.findByPlayer(testPlayer)).thenReturn(predictions);

        // When
        List<PredictionResponse> responses = predictionService.getPlayerPredictions("testuser");

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).predictionId());

        verify(playerRepository).findByUsername("testuser");
        verify(predictionRepository).findByPlayer(testPlayer);
    }

    @Test
    @DisplayName("Should get player game prediction successfully")
    void getPlayerGamePrediction_Found_ReturnsData() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
        when(predictionRepository.findByPlayerAndGame(testPlayer, testGame))
            .thenReturn(Optional.of(testPrediction));

        // When
        Optional<PredictionResponse> response = predictionService.getPlayerGamePrediction("testuser", 1L);

        // Then
        assertTrue(response.isPresent());
        assertEquals(1L, response.get().predictionId());

        verify(playerRepository).findByUsername("testuser");
        verify(gameRepository).findById(1L);
        verify(predictionRepository).findByPlayerAndGame(testPlayer, testGame);
    }

    @Test
    @DisplayName("Should return empty when prediction not found")
    void getPlayerGamePrediction_NotFound_ReturnsEmpty() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(gameRepository.findById(1L)).thenReturn(Optional.of(testGame));
        when(predictionRepository.findByPlayerAndGame(testPlayer, testGame))
            .thenReturn(Optional.empty());

        // When
        Optional<PredictionResponse> response = predictionService.getPlayerGamePrediction("testuser", 1L);

        // Then
        assertFalse(response.isPresent());
    }

    @Test
    @DisplayName("Should delete prediction successfully")
    void deletePrediction_ValidConditions_Success() {
        // Given
        testGame.setKickoffTime(LocalDateTime.now().plusHours(3)); // 3 hours from now
        testPrediction.setGame(testGame);
        
        when(predictionRepository.findById(1L)).thenReturn(Optional.of(testPrediction));

        // When
        predictionService.deletePrediction(1L, "testuser");

        // Then
        verify(predictionRepository).findById(1L);
        verify(predictionRepository).delete(testPrediction);
    }

    @Test
    @DisplayName("Should throw exception when deleting another player's prediction")
    void deletePrediction_WrongOwner_ThrowsException() {
        // Given
        when(predictionRepository.findById(1L)).thenReturn(Optional.of(testPrediction));

        // When & Then
        SecurityException exception = assertThrows(SecurityException.class,
            () -> predictionService.deletePrediction(1L, "wronguser"));
        assertEquals("Cannot delete another player's prediction", exception.getMessage());

        verify(predictionRepository).findById(1L);
        verify(predictionRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should throw exception when deleting after deadline")
    void deletePrediction_AfterDeadline_ThrowsException() {
        // Given
        testGame.setKickoffTime(LocalDateTime.now().minusHours(1)); // 1 hour ago
        testPrediction.setGame(testGame);
        
        when(predictionRepository.findById(1L)).thenReturn(Optional.of(testPrediction));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> predictionService.deletePrediction(1L, "testuser"));
        assertEquals("Cannot delete prediction after deadline", exception.getMessage());

        verify(predictionRepository).findById(1L);
        verify(predictionRepository, never()).delete(any());
    }
}