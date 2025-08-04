package com.voiddeckfootball.footballprediction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GameResultRequest(
    @NotNull
    @Min(0)
    Integer homeScore,
    
    @NotNull
    @Min(0)
    Integer awayScore
) {
}