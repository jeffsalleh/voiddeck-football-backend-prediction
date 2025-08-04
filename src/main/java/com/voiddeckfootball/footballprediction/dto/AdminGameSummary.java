package com.voiddeckfootball.footballprediction.dto;

import com.voiddeckfootball.footballprediction.entity.Game;

import java.time.LocalDateTime;

public record AdminGameSummary(
    Long gameId,
    String homeTeam,
    String awayTeam,
    LocalDateTime kickoffTime,
    Game.GameStatus status,
    Integer homeScore,
    Integer awayScore,
    Boolean isResultVerified,
    Boolean isPointsCalculated,
    String verifiedByUsername,
    LocalDateTime verifiedAt,
    String adminNotes,
    int predictionsCount,
    boolean requiresAttention
) {
    public static AdminGameSummary fromGame(Game game) {
        return new AdminGameSummary(
            game.getId(),
            game.getHomeTeam().getName(),
            game.getAwayTeam().getName(),
            game.getKickoffTime(),
            game.getStatus(),
            game.getHomeScore(),
            game.getAwayScore(),
            game.getIsResultVerified(),
            game.getIsPointsCalculated(),
            game.getVerifiedBy() != null ? game.getVerifiedBy().getUsername() : null,
            game.getVerifiedAt(),
            game.getAdminNotes(),
            game.getPredictions().size(),
            game.requiresAdminVerification()
        );
    }
}