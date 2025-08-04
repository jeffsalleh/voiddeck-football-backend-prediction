package com.voiddeckfootball.footballprediction.dto;

import com.voiddeckfootball.footballprediction.entity.Prediction;

import java.time.LocalDateTime;

public record PredictionResponse(
    Long predictionId,
    Long gameId,
    String homeTeam,
    String awayTeam,
    LocalDateTime kickoffTime,
    Integer predictedHomeScore,
    Integer predictedAwayScore,
    Integer actualHomeScore,
    Integer actualAwayScore,
    Integer pointsAwarded,
    Boolean isProcessed,
    LocalDateTime submittedAt,
    String gameStatus
) {
    public static PredictionResponse fromPrediction(Prediction prediction) {
        return new PredictionResponse(
            prediction.getId(),
            prediction.getGame().getId(),
            prediction.getGame().getHomeTeam().getName(),
            prediction.getGame().getAwayTeam().getName(),
            prediction.getGame().getKickoffTime(),
            prediction.getPredictedHomeScore(),
            prediction.getPredictedAwayScore(),
            prediction.getGame().getHomeScore(),
            prediction.getGame().getAwayScore(),
            prediction.getPointsAwarded(),
            prediction.getIsProcessed(),
            prediction.getSubmittedAt(),
            prediction.getGame().getStatus().toString()
        );
    }
}