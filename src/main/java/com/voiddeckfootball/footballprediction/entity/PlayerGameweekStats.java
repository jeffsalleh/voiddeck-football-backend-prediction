package com.voiddeckfootball.footballprediction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "player_gameweek_stats", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"player_id", "gameweek_id"})
})
public class PlayerGameweekStats extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gameweek_id", nullable = false)
    private Gameweek gameweek;

    @Min(0)
    @Column(name = "points", nullable = false)
    private Integer points = 0;

    @Min(0)
    @Column(name = "correct_results", nullable = false)
    private Integer correctResults = 0;

    @Min(0)
    @Column(name = "exact_scores", nullable = false)
    private Integer exactScores = 0;

    @Min(0)
    @Column(name = "predictions_made", nullable = false)
    private Integer predictionsMade = 0;

    @Column(name = "weekly_rank")
    private Integer weeklyRank;

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Gameweek getGameweek() {
        return gameweek;
    }

    public void setGameweek(Gameweek gameweek) {
        this.gameweek = gameweek;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Integer getCorrectResults() {
        return correctResults;
    }

    public void setCorrectResults(Integer correctResults) {
        this.correctResults = correctResults;
    }

    public Integer getExactScores() {
        return exactScores;
    }

    public void setExactScores(Integer exactScores) {
        this.exactScores = exactScores;
    }

    public Integer getPredictionsMade() {
        return predictionsMade;
    }

    public void setPredictionsMade(Integer predictionsMade) {
        this.predictionsMade = predictionsMade;
    }

    public Integer getWeeklyRank() {
        return weeklyRank;
    }

    public void setWeeklyRank(Integer weeklyRank) {
        this.weeklyRank = weeklyRank;
    }

    public Double getAccuracyPercentage() {
        if (predictionsMade == 0) {
            return 0.0;
        }
        return (double) correctResults / predictionsMade * 100;
    }

    public Double getAveragePoints() {
        if (predictionsMade == 0) {
            return 0.0;
        }
        return (double) points / predictionsMade;
    }
}