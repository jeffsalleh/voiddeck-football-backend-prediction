package com.voiddeckfootball.footballprediction.controller;

import com.voiddeckfootball.footballprediction.dto.PredictionRequest;
import com.voiddeckfootball.footballprediction.dto.PredictionResponse;
import com.voiddeckfootball.footballprediction.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/predictions")
@Tag(name = "Predictions", description = "Prediction management operations")
@SecurityRequirement(name = "bearerAuth")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping
    @Operation(summary = "Submit or update prediction",
               description = "Submit a new prediction or update an existing one for a game")
    @ApiResponse(responseCode = "200", description = "Prediction submitted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data or deadline passed")
    @ApiResponse(responseCode = "401", description = "Authentication required")
    @ApiResponse(responseCode = "404", description = "Game not found")
    public ResponseEntity<PredictionResponse> submitPrediction(
            @Valid @RequestBody PredictionRequest request,
            Authentication authentication) {
        
        String username = authentication.getName();
        PredictionResponse response = predictionService.submitPrediction(request, username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-predictions")
    @Operation(summary = "Get my predictions",
               description = "Returns all predictions made by the authenticated user")
    @ApiResponse(responseCode = "200", description = "List of user predictions")
    @ApiResponse(responseCode = "401", description = "Authentication required")
    public ResponseEntity<List<PredictionResponse>> getMyPredictions(Authentication authentication) {
        String username = authentication.getName();
        List<PredictionResponse> predictions = predictionService.getPlayerPredictions(username);
        return ResponseEntity.ok(predictions);
    }

    @GetMapping("/my-predictions/gameweek/{gameweekId}")
    @Operation(summary = "Get my gameweek predictions",
               description = "Returns user predictions for a specific gameweek")
    @ApiResponse(responseCode = "200", description = "List of gameweek predictions")
    @ApiResponse(responseCode = "401", description = "Authentication required")
    @ApiResponse(responseCode = "404", description = "Gameweek not found")
    public ResponseEntity<List<PredictionResponse>> getMyGameweekPredictions(
            @Parameter(description = "Gameweek ID") @PathVariable Long gameweekId,
            Authentication authentication) {
        
        String username = authentication.getName();
        List<PredictionResponse> predictions = predictionService.getPlayerGameweekPredictions(username, gameweekId);
        return ResponseEntity.ok(predictions);
    }

    @GetMapping("/my-predictions/game/{gameId}")
    @Operation(summary = "Get my prediction for specific game",
               description = "Returns user prediction for a specific game")
    @ApiResponse(responseCode = "200", description = "User prediction for the game")
    @ApiResponse(responseCode = "404", description = "Game or prediction not found")
    @ApiResponse(responseCode = "401", description = "Authentication required")
    public ResponseEntity<PredictionResponse> getMyGamePrediction(
            @Parameter(description = "Game ID") @PathVariable Long gameId,
            Authentication authentication) {
        
        String username = authentication.getName();
        Optional<PredictionResponse> prediction = predictionService.getPlayerGamePrediction(username, gameId);
        return prediction.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/game/{gameId}")
    @Operation(summary = "Get all predictions for a game",
               description = "Returns all predictions made for a specific game (public after deadline)")
    @ApiResponse(responseCode = "200", description = "List of game predictions")
    @ApiResponse(responseCode = "404", description = "Game not found")
    public ResponseEntity<List<PredictionResponse>> getGamePredictions(
            @Parameter(description = "Game ID") @PathVariable Long gameId) {
        
        List<PredictionResponse> predictions = predictionService.getGamePredictions(gameId);
        return ResponseEntity.ok(predictions);
    }

    @DeleteMapping("/{predictionId}")
    @Operation(summary = "Delete prediction",
               description = "Delete a prediction (only allowed before deadline)")
    @ApiResponse(responseCode = "204", description = "Prediction deleted successfully")
    @ApiResponse(responseCode = "400", description = "Cannot delete after deadline")
    @ApiResponse(responseCode = "401", description = "Authentication required")
    @ApiResponse(responseCode = "403", description = "Cannot delete another user's prediction")
    @ApiResponse(responseCode = "404", description = "Prediction not found")
    public ResponseEntity<Void> deletePrediction(
            @Parameter(description = "Prediction ID") @PathVariable Long predictionId,
            Authentication authentication) {
        
        String username = authentication.getName();
        predictionService.deletePrediction(predictionId, username);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid request", "message", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid operation", "message", e.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> handleSecurity(SecurityException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Access denied", "message", e.getMessage()));
    }
}