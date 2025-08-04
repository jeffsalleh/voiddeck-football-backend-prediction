package com.voiddeckfootball.footballprediction.service;

import com.voiddeckfootball.footballprediction.dto.PredictionRequest;
import com.voiddeckfootball.footballprediction.dto.PredictionResponse;
import com.voiddeckfootball.footballprediction.entity.Game;
import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.entity.Prediction;
import com.voiddeckfootball.footballprediction.repository.GameRepository;
import com.voiddeckfootball.footballprediction.repository.PlayerRepository;
import com.voiddeckfootball.footballprediction.repository.PredictionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final int PREDICTION_DEADLINE_HOURS = 2; // From config in real implementation

    public PredictionService(PredictionRepository predictionRepository,
                           GameRepository gameRepository,
                           PlayerRepository playerRepository) {
        this.predictionRepository = predictionRepository;
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
    }

    public PredictionResponse submitPrediction(PredictionRequest request, String username) {
        Player player = playerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + username));

        Game game = gameRepository.findById(request.gameId())
                .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + request.gameId()));

        // Validate prediction timing
        if (!game.canMakePrediction(LocalDateTime.now(), PREDICTION_DEADLINE_HOURS)) {
            throw new IllegalStateException("Prediction deadline has passed or game is not scheduled");
        }

        // Check if prediction already exists
        Optional<Prediction> existingPrediction = predictionRepository.findByPlayerAndGame(player, game);
        
        Prediction prediction;
        if (existingPrediction.isPresent()) {
            // Update existing prediction
            prediction = existingPrediction.get();
            prediction.setPredictedHomeScore(request.predictedHomeScore());
            prediction.setPredictedAwayScore(request.predictedAwayScore());
        } else {
            // Create new prediction
            prediction = new Prediction();
            prediction.setPlayer(player);
            prediction.setGame(game);
            prediction.setPredictedHomeScore(request.predictedHomeScore());
            prediction.setPredictedAwayScore(request.predictedAwayScore());
        }

        Prediction savedPrediction = predictionRepository.save(prediction);
        return PredictionResponse.fromPrediction(savedPrediction);
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> getPlayerPredictions(String username) {
        Player player = playerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + username));

        return predictionRepository.findByPlayer(player)
                .stream()
                .map(PredictionResponse::fromPrediction)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> getPlayerGameweekPredictions(String username, Long gameweekId) {
        Player player = playerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + username));

        // TODO: Get gameweek and filter predictions
        // For now, return all player predictions
        return getPlayerPredictions(username);
    }

    @Transactional(readOnly = true)
    public Optional<PredictionResponse> getPlayerGamePrediction(String username, Long gameId) {
        Player player = playerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + username));

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + gameId));

        return predictionRepository.findByPlayerAndGame(player, game)
                .map(PredictionResponse::fromPrediction);
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> getGamePredictions(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + gameId));

        return predictionRepository.findByGame(game)
                .stream()
                .map(PredictionResponse::fromPrediction)
                .toList();
    }

    public void deletePrediction(Long predictionId, String username) {
        Prediction prediction = predictionRepository.findById(predictionId)
                .orElseThrow(() -> new IllegalArgumentException("Prediction not found with ID: " + predictionId));

        // Verify ownership
        if (!prediction.getPlayer().getUsername().equals(username)) {
            throw new SecurityException("Cannot delete another player's prediction");
        }

        // Check if deletion is allowed (game not started)
        if (!prediction.getGame().canMakePrediction(LocalDateTime.now(), PREDICTION_DEADLINE_HOURS)) {
            throw new IllegalStateException("Cannot delete prediction after deadline");
        }

        predictionRepository.delete(prediction);
    }
}