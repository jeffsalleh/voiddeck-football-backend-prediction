package com.voiddeckfootball.footballprediction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Entity
@Table(name = "player_season_stats", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"player_id", "season_id"})
})
public class PlayerSeasonStats extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @Min(0)
    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;

    @DecimalMin("0.0")
    @Column(name = "average_points", precision = 5, scale = 2)
    private BigDecimal averagePoints = BigDecimal.ZERO;

    @Min(0)
    @Column(name = "best_week_points")
    private Integer bestWeekPoints = 0;

    @Column(name = "best_week_number")
    private Integer bestWeekNumber;

    @Column(name = "current_rank")
    private Integer currentRank;

    @Min(0)
    @Column(name = "games_predicted", nullable = false)
    private Integer gamesPredicted = 0;

    @Min(0)
    @Column(name = "correct_results_total", nullable = false)
    private Integer correctResultsTotal = 0;

    @Min(0)
    @Column(name = "exact_scores_total", nullable = false)
    private Integer exactScoresTotal = 0;

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Season getSeason() {
        return season;
    }

    public void setSeason(Season season) {
        this.season = season;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public BigDecimal getAveragePoints() {
        return averagePoints;
    }

    public void setAveragePoints(BigDecimal averagePoints) {
        this.averagePoints = averagePoints;
    }

    public Integer getBestWeekPoints() {
        return bestWeekPoints;
    }

    public void setBestWeekPoints(Integer bestWeekPoints) {
        this.bestWeekPoints = bestWeekPoints;
    }

    public Integer getBestWeekNumber() {
        return bestWeekNumber;
    }

    public void setBestWeekNumber(Integer bestWeekNumber) {
        this.bestWeekNumber = bestWeekNumber;
    }

    public Integer getCurrentRank() {
        return currentRank;
    }

    public void setCurrentRank(Integer currentRank) {
        this.currentRank = currentRank;
    }

    public Integer getGamesPredicted() {
        return gamesPredicted;
    }

    public void setGamesPredicted(Integer gamesPredicted) {
        this.gamesPredicted = gamesPredicted;
    }

    public Integer getCorrectResultsTotal() {
        return correctResultsTotal;
    }

    public void setCorrectResultsTotal(Integer correctResultsTotal) {
        this.correctResultsTotal = correctResultsTotal;
    }

    public Integer getExactScoresTotal() {
        return exactScoresTotal;
    }

    public void setExactScoresTotal(Integer exactScoresTotal) {
        this.exactScoresTotal = exactScoresTotal;
    }

    public Double getAccuracyPercentage() {
        if (gamesPredicted == 0) {
            return 0.0;
        }
        return (double) correctResultsTotal / gamesPredicted * 100;
    }

    public Double getExactScorePercentage() {
        if (gamesPredicted == 0) {
            return 0.0;
        }
        return (double) exactScoresTotal / gamesPredicted * 100;
    }
}