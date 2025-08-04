package com.voiddeckfootball.footballprediction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "predictions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"player_id", "game_id"})
})
public class Prediction extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @NotNull
    @Min(0)
    @Column(name = "predicted_home_score", nullable = false)
    private Integer predictedHomeScore;

    @NotNull
    @Min(0)
    @Column(name = "predicted_away_score", nullable = false)
    private Integer predictedAwayScore;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "points_awarded")
    private Integer pointsAwarded;

    @Column(name = "is_processed", nullable = false)
    private Boolean isProcessed = false;

    @PrePersist
    public void prePersist() {
        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Integer getPredictedHomeScore() {
        return predictedHomeScore;
    }

    public void setPredictedHomeScore(Integer predictedHomeScore) {
        this.predictedHomeScore = predictedHomeScore;
    }

    public Integer getPredictedAwayScore() {
        return predictedAwayScore;
    }

    public void setPredictedAwayScore(Integer predictedAwayScore) {
        this.predictedAwayScore = predictedAwayScore;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Integer getPointsAwarded() {
        return pointsAwarded;
    }

    public void setPointsAwarded(Integer pointsAwarded) {
        this.pointsAwarded = pointsAwarded;
    }

    public Boolean getIsProcessed() {
        return isProcessed;
    }

    public void setIsProcessed(Boolean isProcessed) {
        this.isProcessed = isProcessed;
    }

    public Game.GameResult getPredictedResult() {
        if (predictedHomeScore > predictedAwayScore) {
            return Game.GameResult.HOME_WIN;
        } else if (predictedAwayScore > predictedHomeScore) {
            return Game.GameResult.AWAY_WIN;
        } else {
            return Game.GameResult.DRAW;
        }
    }

    public boolean isExactScorePrediction(Game game) {
        if (!game.isFinished()) {
            return false;
        }
        return predictedHomeScore.equals(game.getHomeScore()) && 
               predictedAwayScore.equals(game.getAwayScore());
    }

    public boolean isCorrectResultPrediction(Game game) {
        if (!game.isFinished()) {
            return false;
        }
        return getPredictedResult() == game.getResult();
    }

    public String getPredictionDisplay() {
        return predictedHomeScore + " - " + predictedAwayScore;
    }
}