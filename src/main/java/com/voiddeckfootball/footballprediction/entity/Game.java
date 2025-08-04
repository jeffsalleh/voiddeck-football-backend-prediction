package com.voiddeckfootball.footballprediction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "games")
public class Game extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "home_team_id", nullable = false)
    private Team homeTeam;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "away_team_id", nullable = false)
    private Team awayTeam;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gameweek_id", nullable = false)
    private Gameweek gameweek;

    @NotNull
    @Column(name = "kickoff_time", nullable = false)
    private LocalDateTime kickoffTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GameStatus status = GameStatus.SCHEDULED;

    @Min(0)
    @Column(name = "home_score")
    private Integer homeScore;

    @Min(0)
    @Column(name = "away_score")
    private Integer awayScore;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "is_result_verified", nullable = false)
    private Boolean isResultVerified = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_player_id")
    private Player verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "admin_notes", length = 1000)
    private String adminNotes;

    @Column(name = "is_points_calculated", nullable = false)
    private Boolean isPointsCalculated = false;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Prediction> predictions = new ArrayList<>();

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GameResultAudit> auditLog = new ArrayList<>();

    public enum GameStatus {
        SCHEDULED, LIVE, FINISHED, POSTPONED, CANCELLED
    }

    public enum GameResult {
        HOME_WIN, AWAY_WIN, DRAW
    }

    public Team getHomeTeam() {
        return homeTeam;
    }

    public void setHomeTeam(Team homeTeam) {
        this.homeTeam = homeTeam;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public void setAwayTeam(Team awayTeam) {
        this.awayTeam = awayTeam;
    }

    public Gameweek getGameweek() {
        return gameweek;
    }

    public void setGameweek(Gameweek gameweek) {
        this.gameweek = gameweek;
    }

    public LocalDateTime getKickoffTime() {
        return kickoffTime;
    }

    public void setKickoffTime(LocalDateTime kickoffTime) {
        this.kickoffTime = kickoffTime;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public void setHomeScore(Integer homeScore) {
        this.homeScore = homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public void setAwayScore(Integer awayScore) {
        this.awayScore = awayScore;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public List<Prediction> getPredictions() {
        return predictions;
    }

    public void setPredictions(List<Prediction> predictions) {
        this.predictions = predictions;
    }

    public boolean isFinished() {
        return status == GameStatus.FINISHED;
    }

    public boolean canMakePrediction(LocalDateTime currentTime, int hoursBeforeKickoff) {
        if (status != GameStatus.SCHEDULED) {
            return false;
        }
        return currentTime.isBefore(kickoffTime.minusHours(hoursBeforeKickoff));
    }

    public GameResult getResult() {
        if (!isFinished() || homeScore == null || awayScore == null) {
            return null;
        }
        
        if (homeScore > awayScore) {
            return GameResult.HOME_WIN;
        } else if (awayScore > homeScore) {
            return GameResult.AWAY_WIN;
        } else {
            return GameResult.DRAW;
        }
    }

    public boolean isHighScoringGame() {
        if (!isFinished() || homeScore == null || awayScore == null) {
            return false;
        }
        return (homeScore + awayScore) >= 4;
    }

    public String getDisplayName() {
        return homeTeam.getName() + " vs " + awayTeam.getName();
    }

    public Boolean getIsResultVerified() {
        return isResultVerified;
    }

    public void setIsResultVerified(Boolean isResultVerified) {
        this.isResultVerified = isResultVerified;
    }

    public Player getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(Player verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public Boolean getIsPointsCalculated() {
        return isPointsCalculated;
    }

    public void setIsPointsCalculated(Boolean isPointsCalculated) {
        this.isPointsCalculated = isPointsCalculated;
    }

    public List<GameResultAudit> getAuditLog() {
        return auditLog;
    }

    public void setAuditLog(List<GameResultAudit> auditLog) {
        this.auditLog = auditLog;
    }

    public boolean canCalculatePoints() {
        return isFinished() && isResultVerified && homeScore != null && awayScore != null;
    }

    public boolean requiresAdminVerification() {
        return isFinished() && !isResultVerified;
    }

    public void markAsVerified(Player admin, String notes) {
        this.isResultVerified = true;
        this.verifiedBy = admin;
        this.verifiedAt = LocalDateTime.now();
        this.adminNotes = notes;
    }
}