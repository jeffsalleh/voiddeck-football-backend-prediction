package com.voiddeckfootball.footballprediction.controller;

import com.voiddeckfootball.footballprediction.entity.Game;
import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.repository.GameRepository;
import com.voiddeckfootball.footballprediction.repository.GameweekRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/games")
@Tag(name = "Games", description = "Game and fixture operations")
public class GameController {

    private final GameRepository gameRepository;
    private final GameweekRepository gameweekRepository;

    public GameController(GameRepository gameRepository, GameweekRepository gameweekRepository) {
        this.gameRepository = gameRepository;
        this.gameweekRepository = gameweekRepository;
    }

    @GetMapping
    @Operation(summary = "Get all games", 
               description = "Returns paginated list of games, optionally filtered by status")
    @ApiResponse(responseCode = "200", description = "List of games")
    public ResponseEntity<List<Game>> getAllGames(
            @Parameter(description = "Game status filter") @RequestParam(required = false) Game.GameStatus status,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("kickoffTime").ascending());
        
        List<Game> games;
        if (status != null) {
            games = gameRepository.findByStatusOrderByKickoffTime(status);
        } else {
            games = gameRepository.findAll(pageable).getContent();
        }
        
        return ResponseEntity.ok(games);
    }

    @GetMapping("/{gameId}")
    @Operation(summary = "Get game by ID",
               description = "Returns detailed information about a specific game")
    @ApiResponse(responseCode = "200", description = "Game details")
    @ApiResponse(responseCode = "404", description = "Game not found")
    public ResponseEntity<Game> getGameById(@Parameter(description = "Game ID") @PathVariable Long gameId) {
        return gameRepository.findById(gameId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming games",
               description = "Returns list of scheduled games ordered by kickoff time")
    @ApiResponse(responseCode = "200", description = "List of upcoming games")
    public ResponseEntity<List<Game>> getUpcomingGames() {
        List<Game> upcomingGames = gameRepository.findUpcomingGames();
        return ResponseEntity.ok(upcomingGames);
    }

    @GetMapping("/live")
    @Operation(summary = "Get live games",
               description = "Returns list of games currently being played")
    @ApiResponse(responseCode = "200", description = "List of live games")
    public ResponseEntity<List<Game>> getLiveGames() {
        List<Game> liveGames = gameRepository.findLiveGames();
        return ResponseEntity.ok(liveGames);
    }

    @GetMapping("/finished")
    @Operation(summary = "Get finished games",
               description = "Returns list of completed games ordered by kickoff time (most recent first)")
    @ApiResponse(responseCode = "200", description = "List of finished games")
    public ResponseEntity<List<Game>> getFinishedGames(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        List<Game> finishedGames = gameRepository.findFinishedGames();
        
        // Simple pagination simulation (in real scenario, use repository pagination)
        int start = page * size;
        int end = Math.min(start + size, finishedGames.size());
        
        if (start >= finishedGames.size()) {
            return ResponseEntity.ok(List.of());
        }
        
        return ResponseEntity.ok(finishedGames.subList(start, end));
    }

    @GetMapping("/gameweek/{gameweekId}")
    @Operation(summary = "Get games by gameweek",
               description = "Returns all games for a specific gameweek")
    @ApiResponse(responseCode = "200", description = "List of games in gameweek")
    @ApiResponse(responseCode = "404", description = "Gameweek not found")
    public ResponseEntity<List<Game>> getGamesByGameweek(
            @Parameter(description = "Gameweek ID") @PathVariable Long gameweekId) {
        
        return gameweekRepository.findById(gameweekId)
                .map(gameweek -> {
                    List<Game> games = gameRepository.findByGameweekOrderByKickoffTime(gameweek);
                    return ResponseEntity.ok(games);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/current-gameweek")
    @Operation(summary = "Get current gameweek games",
               description = "Returns all games for the currently active gameweek")
    @ApiResponse(responseCode = "200", description = "List of games in current gameweek")
    @ApiResponse(responseCode = "404", description = "No active gameweek found")
    public ResponseEntity<List<Game>> getCurrentGameweekGames() {
        return gameweekRepository.findCurrentActiveGameweek()
                .map(gameweek -> {
                    List<Game> games = gameRepository.findByGameweekOrderByKickoffTime(gameweek);
                    return ResponseEntity.ok(games);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    @Operation(summary = "Get games statistics",
               description = "Returns general statistics about games")
    @ApiResponse(responseCode = "200", description = "Games statistics")
    public ResponseEntity<Map<String, Object>> getGameStats() {
        long totalGames = gameRepository.count();
        long upcomingGames = gameRepository.findUpcomingGames().size();
        long liveGames = gameRepository.findLiveGames().size();
        long finishedGames = gameRepository.findFinishedGames().size();
        
        Map<String, Object> stats = Map.of(
            "totalGames", totalGames,
            "upcomingGames", upcomingGames,
            "liveGames", liveGames,
            "finishedGames", finishedGames
        );
        
        return ResponseEntity.ok(stats);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception e) {
        return ResponseEntity.internalServerError()
                .body(Map.of("error", "Internal server error", "message", e.getMessage()));
    }
}