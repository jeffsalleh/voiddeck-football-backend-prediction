package com.voiddeckfootball.footballprediction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "game_result_audit")
public class GameResultAudit extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_player_id", nullable = false)
    private Player updatedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false)
    private ActionType actionType;

    @Column(name = "previous_home_score")
    private Integer previousHomeScore;

    @Column(name = "previous_away_score")
    private Integer previousAwayScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private Game.GameStatus previousStatus;

    @Column(name = "new_home_score")
    private Integer newHomeScore;

    @Column(name = "new_away_score")
    private Integer newAwayScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private Game.GameStatus newStatus;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "is_points_recalculated", nullable = false)
    private Boolean isPointsRecalculated = false;

    @Column(name = "action_timestamp", nullable = false)
    private LocalDateTime actionTimestamp;

    public enum ActionType {
        RESULT_UPDATED, STATUS_CHANGED, SCORE_CORRECTED, RESULT_FINALIZED
    }

    @PrePersist
    public void prePersist() {
        if (actionTimestamp == null) {
            actionTimestamp = LocalDateTime.now();
        }
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Player getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Player updatedBy) {
        this.updatedBy = updatedBy;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }

    public Integer getPreviousHomeScore() {
        return previousHomeScore;
    }

    public void setPreviousHomeScore(Integer previousHomeScore) {
        this.previousHomeScore = previousHomeScore;
    }

    public Integer getPreviousAwayScore() {
        return previousAwayScore;
    }

    public void setPreviousAwayScore(Integer previousAwayScore) {
        this.previousAwayScore = previousAwayScore;
    }

    public Game.GameStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(Game.GameStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public Integer getNewHomeScore() {
        return newHomeScore;
    }

    public void setNewHomeScore(Integer newHomeScore) {
        this.newHomeScore = newHomeScore;
    }

    public Integer getNewAwayScore() {
        return newAwayScore;
    }

    public void setNewAwayScore(Integer newAwayScore) {
        this.newAwayScore = newAwayScore;
    }

    public Game.GameStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(Game.GameStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Boolean getIsPointsRecalculated() {
        return isPointsRecalculated;
    }

    public void setIsPointsRecalculated(Boolean isPointsRecalculated) {
        this.isPointsRecalculated = isPointsRecalculated;
    }

    public LocalDateTime getActionTimestamp() {
        return actionTimestamp;
    }

    public void setActionTimestamp(LocalDateTime actionTimestamp) {
        this.actionTimestamp = actionTimestamp;
    }
}