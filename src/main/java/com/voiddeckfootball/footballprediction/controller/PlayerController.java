package com.voiddeckfootball.footballprediction.controller;

import com.voiddeckfootball.footballprediction.dto.PlayerResponse;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.repository.PlayerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/players")
@Tag(name = "Players", description = "Player management operations")
public class PlayerController {

    private final PlayerRepository playerRepository;

    public PlayerController(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @GetMapping
    @Operation(summary = "Get all active players",
               description = "Returns list of all active players")
    @ApiResponse(responseCode = "200", description = "List of active players")
    public ResponseEntity<List<PlayerResponse>> getAllActivePlayers() {
        List<PlayerResponse> players = playerRepository.findAllActivePlayers()
                .stream()
                .map(PlayerResponse::fromPlayer)
                .toList();
        return ResponseEntity.ok(players);
    }

    @GetMapping("/{playerId}")
    @Operation(summary = "Get player by ID",
               description = "Returns detailed information about a specific player")
    @ApiResponse(responseCode = "200", description = "Player details")
    @ApiResponse(responseCode = "404", description = "Player not found")
    public ResponseEntity<PlayerResponse> getPlayerById(
            @Parameter(description = "Player ID") @PathVariable Long playerId) {
        
        return playerRepository.findById(playerId)
                .map(PlayerResponse::fromPlayer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    @Operation(summary = "Get my profile",
               description = "Returns the authenticated user's profile information")
    @ApiResponse(responseCode = "200", description = "User profile")
    @ApiResponse(responseCode = "401", description = "Authentication required")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<PlayerResponse> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        return playerRepository.findByUsername(username)
                .map(PlayerResponse::fromPlayer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get player by username",
               description = "Returns player information by username")
    @ApiResponse(responseCode = "200", description = "Player details")
    @ApiResponse(responseCode = "404", description = "Player not found")
    public ResponseEntity<PlayerResponse> getPlayerByUsername(
            @Parameter(description = "Username") @PathVariable String username) {
        
        return playerRepository.findByUsername(username)
                .map(PlayerResponse::fromPlayer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    @Operation(summary = "Get player statistics",
               description = "Returns general statistics about players")
    @ApiResponse(responseCode = "200", description = "Player statistics")
    public ResponseEntity<Map<String, Object>> getPlayerStats() {
        long totalPlayers = playerRepository.count();
        long activePlayers = playerRepository.countActivePlayers();
        long adminPlayers = playerRepository.findByRoleAndIsActiveTrue(Player.PlayerRole.ADMIN).size();
        
        Map<String, Object> stats = Map.of(
            "totalPlayers", totalPlayers,
            "activePlayers", activePlayers,
            "adminPlayers", adminPlayers,
            "regularPlayers", activePlayers - adminPlayers
        );
        
        return ResponseEntity.ok(stats);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception e) {
        return ResponseEntity.internalServerError()
                .body(Map.of("error", "Internal server error", "message", e.getMessage()));
    }
}