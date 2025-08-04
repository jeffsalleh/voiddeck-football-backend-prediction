package com.voiddeckfootball.footballprediction.util;

import com.voiddeckfootball.footballprediction.entity.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Builder utility for creating test data objects
 */
public class TestDataBuilder {

    public static class PlayerBuilder {
        private String username = "testuser";
        private String email = "test@example.com";
        private String firstName = "Test";
        private String lastName = "User";
        private Player.PlayerRole role = Player.PlayerRole.USER;
        private Boolean isActive = true;
        private String passwordHash = "$2a$04$1234567890123456789012345678901234567890123456";

        public PlayerBuilder username(String username) {
            this.username = username;
            return this;
        }

        public PlayerBuilder email(String email) {
            this.email = email;
            return this;
        }

        public PlayerBuilder admin() {
            this.role = Player.PlayerRole.ADMIN;
            return this;
        }

        public PlayerBuilder inactive() {
            this.isActive = false;
            return this;
        }

        public Player build() {
            Player player = new Player();
            player.setUsername(username);
            player.setEmail(email);
            player.setFirstName(firstName);
            player.setLastName(lastName);
            player.setRole(role);
            player.setIsActive(isActive);
            player.setPasswordHash(passwordHash);
            return player;
        }
    }

    public static class SeasonBuilder {
        private String name = "Test Season 2024";
        private LocalDate startDate = LocalDate.of(2024, 3, 1);
        private LocalDate endDate = LocalDate.of(2024, 10, 31);
        private Boolean isActive = true;
        private String league = "Test League";

        public SeasonBuilder name(String name) {
            this.name = name;
            return this;
        }

        public SeasonBuilder inactive() {
            this.isActive = false;
            return this;
        }

        public Season build() {
            Season season = new Season();
            season.setName(name);
            season.setStartDate(startDate);
            season.setEndDate(endDate);
            season.setIsActive(isActive);
            season.setLeague(league);
            return season;
        }
    }

    public static class TeamBuilder {
        private String name = "Test Team";
        private String league = "Test League";
        private String country = "Singapore";

        public TeamBuilder name(String name) {
            this.name = name;
            return this;
        }

        public Team build() {
            Team team = new Team();
            team.setName(name);
            team.setLeague(league);
            team.setCountry(country);
            return team;
        }
    }

    public static class GameweekBuilder {
        private Season season;
        private Integer weekNumber = 1;
        private LocalDateTime startDate = LocalDateTime.of(2024, 4, 1, 0, 0);
        private LocalDateTime endDate = LocalDateTime.of(2024, 4, 7, 23, 59);
        private Boolean isActive = false;

        public GameweekBuilder season(Season season) {
            this.season = season;
            return this;
        }

        public GameweekBuilder weekNumber(Integer weekNumber) {
            this.weekNumber = weekNumber;
            return this;
        }

        public GameweekBuilder active() {
            this.isActive = true;
            return this;
        }

        public Gameweek build() {
            Gameweek gameweek = new Gameweek();
            gameweek.setSeason(season);
            gameweek.setWeekNumber(weekNumber);
            gameweek.setStartDate(startDate);
            gameweek.setEndDate(endDate);
            gameweek.setIsActive(isActive);
            return gameweek;
        }
    }

    public static class GameBuilder {
        private Team homeTeam;
        private Team awayTeam;
        private Gameweek gameweek;
        private LocalDateTime kickoffTime = LocalDateTime.of(2024, 4, 6, 19, 30);
        private Game.GameStatus status = Game.GameStatus.SCHEDULED;
        private Integer homeScore;
        private Integer awayScore;
        private Boolean isResultVerified = false;

        public GameBuilder homeTeam(Team homeTeam) {
            this.homeTeam = homeTeam;
            return this;
        }

        public GameBuilder awayTeam(Team awayTeam) {
            this.awayTeam = awayTeam;
            return this;
        }

        public GameBuilder gameweek(Gameweek gameweek) {
            this.gameweek = gameweek;
            return this;
        }

        public GameBuilder finished(int homeScore, int awayScore) {
            this.status = Game.GameStatus.FINISHED;
            this.homeScore = homeScore;
            this.awayScore = awayScore;
            this.isResultVerified = true;
            return this;
        }

        public GameBuilder scheduled() {
            this.status = Game.GameStatus.SCHEDULED;
            return this;
        }

        public Game build() {
            Game game = new Game();
            game.setHomeTeam(homeTeam);
            game.setAwayTeam(awayTeam);
            game.setGameweek(gameweek);
            game.setKickoffTime(kickoffTime);
            game.setStatus(status);
            game.setHomeScore(homeScore);
            game.setAwayScore(awayScore);
            game.setIsResultVerified(isResultVerified);
            return game;
        }
    }

    public static class PredictionBuilder {
        private Player player;
        private Game game;
        private Integer predictedHomeScore = 1;
        private Integer predictedAwayScore = 0;
        private Integer pointsAwarded;
        private Boolean isProcessed = false;

        public PredictionBuilder player(Player player) {
            this.player = player;
            return this;
        }

        public PredictionBuilder game(Game game) {
            this.game = game;
            return this;
        }

        public PredictionBuilder scores(int home, int away) {
            this.predictedHomeScore = home;
            this.predictedAwayScore = away;
            return this;
        }

        public PredictionBuilder processed(int points) {
            this.pointsAwarded = points;
            this.isProcessed = true;
            return this;
        }

        public Prediction build() {
            Prediction prediction = new Prediction();
            prediction.setPlayer(player);
            prediction.setGame(game);
            prediction.setPredictedHomeScore(predictedHomeScore);
            prediction.setPredictedAwayScore(predictedAwayScore);
            prediction.setPointsAwarded(pointsAwarded);
            prediction.setIsProcessed(isProcessed);
            return prediction;
        }
    }

    // Factory methods
    public static PlayerBuilder player() {
        return new PlayerBuilder();
    }

    public static SeasonBuilder season() {
        return new SeasonBuilder();
    }

    public static TeamBuilder team() {
        return new TeamBuilder();
    }

    public static GameweekBuilder gameweek() {
        return new GameweekBuilder();
    }

    public static GameBuilder game() {
        return new GameBuilder();
    }

    public static PredictionBuilder prediction() {
        return new PredictionBuilder();
    }
}