package com.voiddeckfootball.footballprediction.dto;

import com.voiddeckfootball.footballprediction.entity.Game;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GameResultUpdateRequest(
    @NotNull
    @Min(0)
    Integer homeScore,
    
    @NotNull
    @Min(0)
    Integer awayScore,
    
    @NotNull
    Game.GameStatus status,
    
    @Size(max = 1000)
    String adminNotes,
    
    @Size(max = 500)
    String reason,
    
    Boolean verifyResult
) {
    public GameResultUpdateRequest {
        if (verifyResult == null) {
            verifyResult = true;
        }
    }
}