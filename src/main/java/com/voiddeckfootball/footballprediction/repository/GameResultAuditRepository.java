package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Game;
import com.voiddeckfootball.footballprediction.entity.GameResultAudit;
import com.voiddeckfootball.footballprediction.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GameResultAuditRepository extends JpaRepository<GameResultAudit, Long> {

    List<GameResultAudit> findByGameOrderByActionTimestampDesc(Game game);

    List<GameResultAudit> findByUpdatedByOrderByActionTimestampDesc(Player updatedBy);

    @Query("SELECT gra FROM GameResultAudit gra WHERE gra.actionTimestamp BETWEEN :startDate AND :endDate ORDER BY gra.actionTimestamp DESC")
    List<GameResultAudit> findByActionTimestampBetween(@Param("startDate") LocalDateTime startDate, 
                                                      @Param("endDate") LocalDateTime endDate);

    @Query("SELECT gra FROM GameResultAudit gra WHERE gra.actionType = :actionType ORDER BY gra.actionTimestamp DESC")
    List<GameResultAudit> findByActionType(@Param("actionType") GameResultAudit.ActionType actionType);

    @Query("SELECT gra FROM GameResultAudit gra WHERE gra.isPointsRecalculated = false AND gra.actionType IN ('RESULT_UPDATED', 'SCORE_CORRECTED')")
    List<GameResultAudit> findUnprocessedResultChanges();

    @Query("SELECT gra FROM GameResultAudit gra WHERE gra.game.gameweek.season.isActive = true ORDER BY gra.actionTimestamp DESC")
    List<GameResultAudit> findRecentAuditsInActiveSeason();

    @Query("SELECT COUNT(gra) FROM GameResultAudit gra WHERE gra.game = :game")
    long countByGame(@Param("game") Game game);

    @Query("SELECT COUNT(gra) FROM GameResultAudit gra WHERE gra.updatedBy = :admin AND gra.actionTimestamp >= :since")
    long countByAdminSince(@Param("admin") Player admin, @Param("since") LocalDateTime since);

    // Additional method for tests  
    List<GameResultAudit> findAllByOrderByActionTimestampDesc();
}