package com.voiddeckfootball.footballprediction.dto;

import com.voiddeckfootball.footballprediction.entity.PlayerGameweekStats;
import com.voiddeckfootball.footballprediction.entity.PlayerSeasonStats;

import java.math.BigDecimal;

public record LeaderboardEntry(
    Integer rank,
    String username,
    String fullName,
    Integer points,
    BigDecimal averagePoints,
    Integer correctResults,
    Integer exactScores,
    Integer gamesPredicted,
    Double accuracyPercentage
) {
    public static LeaderboardEntry fromSeasonStats(PlayerSeasonStats stats, Integer rank) {
        return new LeaderboardEntry(
            rank,
            stats.getPlayer().getUsername(),
            stats.getPlayer().getFullName(),
            stats.getTotalPoints(),
            stats.getAveragePoints(),
            stats.getCorrectResultsTotal(),
            stats.getExactScoresTotal(),
            stats.getGamesPredicted(),
            stats.getAccuracyPercentage()
        );
    }

    public static LeaderboardEntry fromGameweekStats(PlayerGameweekStats stats, Integer rank) {
        return new LeaderboardEntry(
            rank,
            stats.getPlayer().getUsername(),
            stats.getPlayer().getFullName(),
            stats.getPoints(),
            BigDecimal.valueOf(stats.getAveragePoints()),
            stats.getCorrectResults(),
            stats.getExactScores(),
            stats.getPredictionsMade(),
            stats.getAccuracyPercentage()
        );
    }
}