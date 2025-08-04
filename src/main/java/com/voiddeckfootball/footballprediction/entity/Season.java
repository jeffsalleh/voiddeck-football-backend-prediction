package com.voiddeckfootball.footballprediction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "seasons")
public class Season extends BaseEntity {

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false;

    @Column(name = "league")
    private String league;

    @OneToMany(mappedBy = "season", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Gameweek> gameweeks = new ArrayList<>();

    @OneToMany(mappedBy = "season", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PlayerSeasonStats> playerStats = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getLeague() {
        return league;
    }

    public void setLeague(String league) {
        this.league = league;
    }

    public List<Gameweek> getGameweeks() {
        return gameweeks;
    }

    public void setGameweeks(List<Gameweek> gameweeks) {
        this.gameweeks = gameweeks;
    }

    public List<PlayerSeasonStats> getPlayerStats() {
        return playerStats;
    }

    public void setPlayerStats(List<PlayerSeasonStats> playerStats) {
        this.playerStats = playerStats;
    }

    public boolean isCurrentlyActive() {
        LocalDate now = LocalDate.now();
        return isActive && !startDate.isAfter(now) && !endDate.isBefore(now);
    }
}