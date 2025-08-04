package com.voiddeckfootball.footballprediction.controller;

import com.voiddeckfootball.footballprediction.dto.LeaderboardEntry;
import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.entity.Season;
import com.voiddeckfootball.footballprediction.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/rankings")
@Tag(name = "Rankings", description = "Leaderboard and ranking operations")
public class RankingController {

    private final PlayerSeasonStatsRepository seasonStatsRepository;
    private final PlayerGameweekStatsRepository gameweekStatsRepository;
    private final SeasonRepository seasonRepository;
    private final GameweekRepository gameweekRepository;

    public RankingController(PlayerSeasonStatsRepository seasonStatsRepository,
                           PlayerGameweekStatsRepository gameweekStatsRepository,
                           SeasonRepository seasonRepository,
                           GameweekRepository gameweekRepository) {
        this.seasonStatsRepository = seasonStatsRepository;
        this.gameweekStatsRepository = gameweekStatsRepository;
        this.seasonRepository = seasonRepository;
        this.gameweekRepository = gameweekRepository;
    }

    @GetMapping("/season/current")
    @Operation(summary = "Get current season leaderboard",
               description = "Returns the leaderboard for the currently active season")
    @ApiResponse(responseCode = "200", description = "Current season leaderboard")
    @ApiResponse(responseCode = "404", description = "No active season found")
    public ResponseEntity<List<LeaderboardEntry>> getCurrentSeasonLeaderboard() {
        List<LeaderboardEntry> leaderboard = seasonStatsRepository.findActiveSeasonLeaderboard()
                .stream()
                .map(stats -> {
                    AtomicInteger rank = new AtomicInteger(1);
                    return LeaderboardEntry.fromSeasonStats(stats, rank.getAndIncrement());
                })
                .toList();

        // Assign proper rankings
        List<LeaderboardEntry> rankedLeaderboard = assignRankings(leaderboard);
        return ResponseEntity.ok(rankedLeaderboard);
    }

    @GetMapping("/season/{seasonId}")
    @Operation(summary = "Get season leaderboard",
               description = "Returns the leaderboard for a specific season")
    @ApiResponse(responseCode = "200", description = "Season leaderboard")
    @ApiResponse(responseCode = "404", description = "Season not found")
    public ResponseEntity<List<LeaderboardEntry>> getSeasonLeaderboard(
            @Parameter(description = "Season ID") @PathVariable Long seasonId) {
        
        return seasonRepository.findById(seasonId)
                .map(season -> {
                    List<LeaderboardEntry> leaderboard = seasonStatsRepository.findBySeasonOrderByPointsDesc(season)
                            .stream()
                            .map(stats -> LeaderboardEntry.fromSeasonStats(stats, 0)) // Rank will be assigned later
                            .toList();
                    
                    List<LeaderboardEntry> rankedLeaderboard = assignRankings(leaderboard);
                    return ResponseEntity.ok(rankedLeaderboard);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/gameweek/current")
    @Operation(summary = "Get current gameweek leaderboard",
               description = "Returns the leaderboard for the currently active gameweek")
    @ApiResponse(responseCode = "200", description = "Current gameweek leaderboard")
    @ApiResponse(responseCode = "404", description = "No active gameweek found")
    public ResponseEntity<List<LeaderboardEntry>> getCurrentGameweekLeaderboard() {
        return gameweekRepository.findCurrentActiveGameweek()
                .map(gameweek -> {
                    List<LeaderboardEntry> leaderboard = gameweekStatsRepository.findByGameweekOrderByPointsDesc(gameweek)
                            .stream()
                            .map(stats -> LeaderboardEntry.fromGameweekStats(stats, 0)) // Rank will be assigned later
                            .toList();
                    
                    List<LeaderboardEntry> rankedLeaderboard = assignRankings(leaderboard);
                    return ResponseEntity.ok(rankedLeaderboard);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/gameweek/{gameweekId}")
    @Operation(summary = "Get gameweek leaderboard",
               description = "Returns the leaderboard for a specific gameweek")
    @ApiResponse(responseCode = "200", description = "Gameweek leaderboard")
    @ApiResponse(responseCode = "404", description = "Gameweek not found")
    public ResponseEntity<List<LeaderboardEntry>> getGameweekLeaderboard(
            @Parameter(description = "Gameweek ID") @PathVariable Long gameweekId) {
        
        return gameweekRepository.findById(gameweekId)
                .map(gameweek -> {
                    List<LeaderboardEntry> leaderboard = gameweekStatsRepository.findByGameweekOrderByPointsDesc(gameweek)
                            .stream()
                            .map(stats -> LeaderboardEntry.fromGameweekStats(stats, 0)) // Rank will be assigned later
                            .toList();
                    
                    List<LeaderboardEntry> rankedLeaderboard = assignRankings(leaderboard);
                    return ResponseEntity.ok(rankedLeaderboard);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/season/{seasonId}/top/{count}")
    @Operation(summary = "Get top N players for season",
               description = "Returns the top N players for a specific season")
    @ApiResponse(responseCode = "200", description = "Top players for season")
    @ApiResponse(responseCode = "404", description = "Season not found")
    public ResponseEntity<List<LeaderboardEntry>> getTopPlayersForSeason(
            @Parameter(description = "Season ID") @PathVariable Long seasonId,
            @Parameter(description = "Number of top players to return") @PathVariable Integer count) {
        
        return seasonRepository.findById(seasonId)
                .map(season -> {
                    List<LeaderboardEntry> topPlayers = seasonStatsRepository.findTopRankedInSeason(season, count)
                            .stream()
                            .map(stats -> LeaderboardEntry.fromSeasonStats(stats, stats.getCurrentRank()))
                            .toList();
                    
                    return ResponseEntity.ok(topPlayers);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/gameweek/{gameweekId}/top/{count}")
    @Operation(summary = "Get top N players for gameweek",
               description = "Returns the top N players for a specific gameweek")
    @ApiResponse(responseCode = "200", description = "Top players for gameweek")
    @ApiResponse(responseCode = "404", description = "Gameweek not found")
    public ResponseEntity<List<LeaderboardEntry>> getTopPlayersForGameweek(
            @Parameter(description = "Gameweek ID") @PathVariable Long gameweekId,
            @Parameter(description = "Number of top players to return") @PathVariable Integer count) {
        
        return gameweekRepository.findById(gameweekId)
                .map(gameweek -> {
                    List<LeaderboardEntry> topPlayers = gameweekStatsRepository.findTopRankedInGameweek(gameweek, count)
                            .stream()
                            .map(stats -> LeaderboardEntry.fromGameweekStats(stats, stats.getWeeklyRank()))
                            .toList();
                    
                    return ResponseEntity.ok(topPlayers);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    @Operation(summary = "Get ranking statistics",
               description = "Returns general statistics about rankings and participation")
    @ApiResponse(responseCode = "200", description = "Ranking statistics")
    public ResponseEntity<Map<String, Object>> getRankingStats() {
        // Get current season stats if available
        long activeSeasonParticipants = seasonStatsRepository.findActiveSeasonLeaderboard().size();
        
        // Get current gameweek stats if available
        long currentGameweekParticipants = gameweekRepository.findCurrentActiveGameweek()
                .map(gameweek -> gameweekStatsRepository.countByGameweek(gameweek))
                .orElse(0L);
        
        Map<String, Object> stats = Map.of(
            "activeSeasonParticipants", activeSeasonParticipants,
            "currentGameweekParticipants", currentGameweekParticipants,
            "hasActiveSeason", activeSeasonParticipants > 0,
            "hasActiveGameweek", currentGameweekParticipants > 0
        );
        
        return ResponseEntity.ok(stats);
    }

    private List<LeaderboardEntry> assignRankings(List<LeaderboardEntry> entries) {
        AtomicInteger currentRank = new AtomicInteger(1);
        AtomicInteger previousPoints = new AtomicInteger(-1);
        AtomicInteger actualRank = new AtomicInteger(1);

        return entries.stream()
                .map(entry -> {
                    if (previousPoints.get() != entry.points()) {
                        actualRank.set(currentRank.get());
                        previousPoints.set(entry.points());
                    }
                    currentRank.incrementAndGet();
                    
                    return new LeaderboardEntry(
                        actualRank.get(),
                        entry.username(),
                        entry.fullName(),
                        entry.points(),
                        entry.averagePoints(),
                        entry.correctResults(),
                        entry.exactScores(),
                        entry.gamesPredicted(),
                        entry.accuracyPercentage()
                    );
                })
                .toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception e) {
        return ResponseEntity.internalServerError()
                .body(Map.of("error", "Internal server error", "message", e.getMessage()));
    }
}