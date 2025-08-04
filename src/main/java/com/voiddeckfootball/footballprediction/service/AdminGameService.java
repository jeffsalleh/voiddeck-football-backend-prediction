package com.voiddeckfootball.footballprediction.service;

import com.voiddeckfootball.footballprediction.dto.AdminGameSummary;
import com.voiddeckfootball.footballprediction.dto.GameResultUpdateRequest;
import com.voiddeckfootball.footballprediction.dto.GameVerificationRequest;
import com.voiddeckfootball.footballprediction.entity.*;
import com.voiddeckfootball.footballprediction.repository.GameRepository;
import com.voiddeckfootball.footballprediction.repository.GameResultAuditRepository;
import com.voiddeckfootball.footballprediction.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AdminGameService {

    private final GameRepository gameRepository;
    private final GameResultAuditRepository auditRepository;
    private final PlayerRepository playerRepository;
    private final PointsCalculationService pointsCalculationService;

    public AdminGameService(GameRepository gameRepository,
                           GameResultAuditRepository auditRepository,
                           PlayerRepository playerRepository,
                           PointsCalculationService pointsCalculationService) {
        this.gameRepository = gameRepository;
        this.auditRepository = auditRepository;
        this.playerRepository = playerRepository;
        this.pointsCalculationService = pointsCalculationService;
    }

    public List<AdminGameSummary> getGamesAwaitingVerification() {
        return gameRepository.findFinishedGamesAwaitingVerification()
                .stream()
                .map(AdminGameSummary::fromGame)
                .toList();
    }

    public List<AdminGameSummary> getVerifiedGamesAwaitingCalculation() {
        return gameRepository.findVerifiedGamesAwaitingPointsCalculation()
                .stream()
                .map(AdminGameSummary::fromGame)
                .toList();
    }

    public AdminGameSummary updateGameResult(Long gameId, GameResultUpdateRequest request, String adminUsername) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + gameId));
        
        Player admin = playerRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminUsername));

        if (admin.getRole() != Player.PlayerRole.ADMIN) {
            throw new SecurityException("Only administrators can update game results");
        }

        // Create audit record before changes
        GameResultAudit audit = createAuditRecord(game, admin, request);
        
        // Store previous values for audit
        audit.setPreviousHomeScore(game.getHomeScore());
        audit.setPreviousAwayScore(game.getAwayScore());
        audit.setPreviousStatus(game.getStatus());
        
        // Update game
        game.setHomeScore(request.homeScore());
        game.setAwayScore(request.awayScore());
        game.setStatus(request.status());
        game.setAdminNotes(request.adminNotes());
        
        // Set new values in audit
        audit.setNewHomeScore(request.homeScore());
        audit.setNewAwayScore(request.awayScore());
        audit.setNewStatus(request.status());
        
        if (request.verifyResult()) {
            game.markAsVerified(admin, request.adminNotes());
            audit.setActionType(GameResultAudit.ActionType.RESULT_FINALIZED);
        } else {
            audit.setActionType(GameResultAudit.ActionType.RESULT_UPDATED);
        }

        // If result was already verified and we're changing scores, mark for recalculation
        if (game.getIsPointsCalculated() && hasScoreChanged(audit)) {
            game.setIsPointsCalculated(false);
            audit.setIsPointsRecalculated(false);
        }

        auditRepository.save(audit);
        Game savedGame = gameRepository.save(game);
        
        return AdminGameSummary.fromGame(savedGame);
    }

    public AdminGameSummary verifyGameResult(Long gameId, GameVerificationRequest request, String adminUsername) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + gameId));
        
        Player admin = playerRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminUsername));

        if (admin.getRole() != Player.PlayerRole.ADMIN) {
            throw new SecurityException("Only administrators can verify game results");
        }

        if (!game.isFinished()) {
            throw new IllegalStateException("Cannot verify result for game that is not finished");
        }

        if (game.getHomeScore() == null || game.getAwayScore() == null) {
            throw new IllegalStateException("Cannot verify game without scores");
        }

        // Create audit record
        GameResultAudit audit = new GameResultAudit();
        audit.setGame(game);
        audit.setUpdatedBy(admin);
        audit.setActionType(GameResultAudit.ActionType.RESULT_FINALIZED);
        audit.setReason(request.reason());
        audit.setActionTimestamp(LocalDateTime.now());

        if (request.verified()) {
            game.markAsVerified(admin, request.adminNotes());
        } else {
            game.setIsResultVerified(false);
            game.setVerifiedBy(null);
            game.setVerifiedAt(null);
            game.setAdminNotes(request.adminNotes());
        }

        auditRepository.save(audit);
        Game savedGame = gameRepository.save(game);
        
        return AdminGameSummary.fromGame(savedGame);
    }

    public List<AdminGameSummary> calculatePointsForVerifiedGames(String adminUsername) {
        Player admin = playerRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + adminUsername));

        if (admin.getRole() != Player.PlayerRole.ADMIN) {
            throw new SecurityException("Only administrators can trigger points calculation");
        }

        List<Game> verifiedGames = gameRepository.findVerifiedGamesAwaitingPointsCalculation();
        
        for (Game game : verifiedGames) {
            try {
                pointsCalculationService.calculatePointsForGame(game);
                game.setIsPointsCalculated(true);
                gameRepository.save(game);
            } catch (Exception e) {
                // Log error but continue with other games
                System.err.println("Failed to calculate points for game " + game.getId() + ": " + e.getMessage());
            }
        }
        
        return verifiedGames.stream()
                .map(AdminGameSummary::fromGame)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GameResultAudit> getGameAuditHistory(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + gameId));
        
        return auditRepository.findByGameOrderByActionTimestampDesc(game);
    }

    @Transactional(readOnly = true)
    public long getUnverifiedGamesCount() {
        return gameRepository.countUnverifiedFinishedGames();
    }

    @Transactional(readOnly = true)
    public long getGamesAwaitingCalculationCount() {
        return gameRepository.countVerifiedGamesAwaitingCalculation();
    }

    private GameResultAudit createAuditRecord(Game game, Player admin, GameResultUpdateRequest request) {
        GameResultAudit audit = new GameResultAudit();
        audit.setGame(game);
        audit.setUpdatedBy(admin);
        audit.setReason(request.reason());
        audit.setActionTimestamp(LocalDateTime.now());
        return audit;
    }

    private boolean hasScoreChanged(GameResultAudit audit) {
        return !audit.getPreviousHomeScore().equals(audit.getNewHomeScore()) ||
               !audit.getPreviousAwayScore().equals(audit.getNewAwayScore());
    }
}