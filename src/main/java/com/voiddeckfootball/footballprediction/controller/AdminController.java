package com.voiddeckfootball.footballprediction.controller;

import com.voiddeckfootball.footballprediction.dto.AdminGameSummary;
import com.voiddeckfootball.footballprediction.dto.GameResultUpdateRequest;
import com.voiddeckfootball.footballprediction.dto.GameVerificationRequest;
import com.voiddeckfootball.footballprediction.entity.GameResultAudit;
import com.voiddeckfootball.footballprediction.service.AdminGameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin", description = "Administrative operations for game management")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminGameService adminGameService;

    public AdminController(AdminGameService adminGameService) {
        this.adminGameService = adminGameService;
    }

    @GetMapping("/games/pending-verification")
    @Operation(summary = "Get games awaiting admin verification", 
               description = "Returns list of finished games that need admin verification before points calculation")
    @ApiResponse(responseCode = "200", description = "List of games awaiting verification")
    public ResponseEntity<List<AdminGameSummary>> getGamesAwaitingVerification() {
        List<AdminGameSummary> games = adminGameService.getGamesAwaitingVerification();
        return ResponseEntity.ok(games);
    }

    @GetMapping("/games/pending-calculation")
    @Operation(summary = "Get verified games awaiting points calculation",
               description = "Returns list of verified games ready for points calculation")
    @ApiResponse(responseCode = "200", description = "List of games ready for points calculation")
    public ResponseEntity<List<AdminGameSummary>> getGamesAwaitingCalculation() {
        List<AdminGameSummary> games = adminGameService.getVerifiedGamesAwaitingCalculation();
        return ResponseEntity.ok(games);
    }

    @PostMapping("/games/{gameId}/result")
    @Operation(summary = "Update game result",
               description = "Update the final score and status of a game. Optionally verify the result.")
    @ApiResponse(responseCode = "200", description = "Game result updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "404", description = "Game not found")
    @ApiResponse(responseCode = "403", description = "Admin access required")
    public ResponseEntity<AdminGameSummary> updateGameResult(
            @Parameter(description = "Game ID") @PathVariable Long gameId,
            @Valid @RequestBody GameResultUpdateRequest request,
            Authentication authentication) {
        
        String adminUsername = authentication.getName();
        AdminGameSummary updatedGame = adminGameService.updateGameResult(gameId, request, adminUsername);
        return ResponseEntity.ok(updatedGame);
    }

    @PostMapping("/games/{gameId}/verify")
    @Operation(summary = "Verify game result",
               description = "Mark a game result as verified or unverified. Only verified games can have points calculated.")
    @ApiResponse(responseCode = "200", description = "Game verification status updated")
    @ApiResponse(responseCode = "400", description = "Invalid request or game state")
    @ApiResponse(responseCode = "404", description = "Game not found")
    @ApiResponse(responseCode = "403", description = "Admin access required")
    public ResponseEntity<AdminGameSummary> verifyGameResult(
            @Parameter(description = "Game ID") @PathVariable Long gameId,
            @Valid @RequestBody GameVerificationRequest request,
            Authentication authentication) {
        
        String adminUsername = authentication.getName();
        AdminGameSummary verifiedGame = adminGameService.verifyGameResult(gameId, request, adminUsername);
        return ResponseEntity.ok(verifiedGame);
    }

    @PostMapping("/games/calculate-points")
    @Operation(summary = "Calculate points for verified games",
               description = "Trigger points calculation for all verified games that haven't been processed yet")
    @ApiResponse(responseCode = "200", description = "Points calculation completed")
    @ApiResponse(responseCode = "500", description = "Error during points calculation")
    public ResponseEntity<List<AdminGameSummary>> calculatePointsForVerifiedGames(
            Authentication authentication) {
        
        String adminUsername = authentication.getName();
        List<AdminGameSummary> processedGames = adminGameService.calculatePointsForVerifiedGames(adminUsername);
        return ResponseEntity.ok(processedGames);
    }

    @GetMapping("/games/{gameId}/audit")
    @Operation(summary = "Get game audit history",
               description = "Returns the complete audit trail for a specific game")
    @ApiResponse(responseCode = "200", description = "Game audit history")
    @ApiResponse(responseCode = "404", description = "Game not found")
    public ResponseEntity<List<GameResultAudit>> getGameAuditHistory(
            @Parameter(description = "Game ID") @PathVariable Long gameId) {
        
        List<GameResultAudit> auditHistory = adminGameService.getGameAuditHistory(gameId);
        return ResponseEntity.ok(auditHistory);
    }

    @GetMapping("/dashboard/stats")
    @Operation(summary = "Get admin dashboard statistics",
               description = "Returns key statistics for the admin dashboard")
    @ApiResponse(responseCode = "200", description = "Dashboard statistics")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        long unverifiedCount = adminGameService.getUnverifiedGamesCount();
        long awaitingCalculationCount = adminGameService.getGamesAwaitingCalculationCount();
        
        Map<String, Object> stats = Map.of(
            "unverifiedGamesCount", unverifiedCount,
            "gamesAwaitingCalculationCount", awaitingCalculationCount,
            "totalPendingActions", unverifiedCount + awaitingCalculationCount
        );
        
        return ResponseEntity.ok(stats);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid request", "message", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid operation", "message", e.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> handleSecurity(SecurityException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Access denied", "message", e.getMessage()));
    }
}