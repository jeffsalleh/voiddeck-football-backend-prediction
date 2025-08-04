package com.voiddeckfootball.footballprediction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PredictionRequest(
    @NotNull
    Long gameId,
    
    @NotNull
    @Min(0)
    Integer predictedHomeScore,
    
    @NotNull
    @Min(0)
    Integer predictedAwayScore
) {}