package com.voiddeckfootball.footballprediction.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("football.prediction")
public record FootballConfig(
    ScoringRules scoring,
    PredictionWindow predictionWindow,
    ExternalApi externalApi,
    Admin admin
) {
    public record ScoringRules(
        int exactScore,
        int correctResult,
        int wrongPrediction,
        int highScoringBonus,
        int upsetBonus
    ) {}

    public record PredictionWindow(
        int hoursBeforeKickoff
    ) {}

    public record ExternalApi(
        String sportsDbUrl,
        String apiKey
    ) {}

    public record Admin(
        String defaultUsername,
        String defaultPassword
    ) {}
}