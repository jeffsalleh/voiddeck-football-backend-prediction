package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Game;
import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByPlayerAndGame(Player player, Game game);

    List<Prediction> findByPlayer(Player player);

    List<Prediction> findByGame(Game game);

    @Query("SELECT p FROM Prediction p WHERE p.player = :player AND p.game.gameweek = :gameweek ORDER BY p.game.kickoffTime")
    List<Prediction> findByPlayerAndGameweek(@Param("player") Player player, @Param("gameweek") Gameweek gameweek);

    @Query("SELECT p FROM Prediction p WHERE p.game.gameweek = :gameweek ORDER BY p.player.username, p.game.kickoffTime")
    List<Prediction> findByGameweek(@Param("gameweek") Gameweek gameweek);

    @Query("SELECT p FROM Prediction p WHERE p.game.status = 'FINISHED' AND p.isProcessed = false")
    List<Prediction> findUnprocessedPredictionsForFinishedGames();

    @Query("SELECT p FROM Prediction p WHERE p.player = :player AND p.game.status = 'FINISHED' ORDER BY p.game.kickoffTime DESC")
    List<Prediction> findByPlayerForFinishedGames(@Param("player") Player player);

    @Query("SELECT COUNT(p) FROM Prediction p WHERE p.player = :player")
    long countByPlayer(@Param("player") Player player);

    @Query("SELECT COUNT(p) FROM Prediction p WHERE p.game = :game")
    long countByGame(@Param("game") Game game);

    @Query("SELECT COUNT(p) FROM Prediction p WHERE p.player = :player AND p.game.gameweek = :gameweek")
    long countByPlayerAndGameweek(@Param("player") Player player, @Param("gameweek") Gameweek gameweek);

    @Query("SELECT p FROM Prediction p WHERE p.player = :player AND p.pointsAwarded IS NOT NULL ORDER BY p.game.kickoffTime DESC")
    List<Prediction> findScoredPredictionsByPlayer(@Param("player") Player player);

    @Query("SELECT p FROM Prediction p WHERE p.game.gameweek.season.isActive = true AND p.player = :player ORDER BY p.game.kickoffTime")
    List<Prediction> findByPlayerInActiveSeason(@Param("player") Player player);

    boolean existsByPlayerAndGame(Player player, Game game);

    @Query("SELECT AVG(p.pointsAwarded) FROM Prediction p WHERE p.player = :player AND p.pointsAwarded IS NOT NULL")
    Double findAveragePointsByPlayer(@Param("player") Player player);

    @Query("SELECT SUM(p.pointsAwarded) FROM Prediction p WHERE p.player = :player AND p.pointsAwarded IS NOT NULL")
    Long findTotalPointsByPlayer(@Param("player") Player player);

    // Additional methods for tests
    List<Prediction> findByGame_Gameweek(Gameweek gameweek);
    
    List<Prediction> findByIsProcessedFalse();
    
    List<Prediction> findByIsProcessedTrue();
    
    List<Prediction> findByPlayerAndGame_Gameweek(Player player, Gameweek gameweek);
}