package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Game;
import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    List<Game> findByGameweekOrderByKickoffTime(Gameweek gameweek);

    List<Game> findByStatusOrderByKickoffTime(Game.GameStatus status);

    @Query("SELECT g FROM Game g WHERE g.status = :status AND g.kickoffTime BETWEEN :startTime AND :endTime ORDER BY g.kickoffTime")
    List<Game> findByStatusAndKickoffTimeBetween(@Param("status") Game.GameStatus status, 
                                                @Param("startTime") LocalDateTime startTime, 
                                                @Param("endTime") LocalDateTime endTime);

    @Query("SELECT g FROM Game g WHERE g.homeTeam = :team OR g.awayTeam = :team ORDER BY g.kickoffTime DESC")
    List<Game> findByTeam(@Param("team") Team team);

    @Query("SELECT g FROM Game g WHERE (g.homeTeam = :homeTeam AND g.awayTeam = :awayTeam) OR (g.homeTeam = :awayTeam AND g.awayTeam = :homeTeam) ORDER BY g.kickoffTime DESC")
    List<Game> findByTeams(@Param("homeTeam") Team homeTeam, @Param("awayTeam") Team awayTeam);

    Optional<Game> findByExternalId(String externalId);

    @Query("SELECT g FROM Game g WHERE g.status = 'SCHEDULED' AND g.kickoffTime > CURRENT_TIMESTAMP ORDER BY g.kickoffTime")
    List<Game> findUpcomingGames();

    @Query("SELECT g FROM Game g WHERE g.status = 'FINISHED' ORDER BY g.kickoffTime DESC")
    List<Game> findFinishedGames();

    @Query("SELECT g FROM Game g WHERE g.status = 'LIVE' ORDER BY g.kickoffTime")
    List<Game> findLiveGames();

    @Query("SELECT g FROM Game g WHERE g.gameweek.season.isActive = true AND g.status = 'SCHEDULED' ORDER BY g.kickoffTime")
    List<Game> findScheduledGamesInActiveSeason();

    @Query("SELECT g FROM Game g WHERE g.gameweek = :gameweek AND g.status = 'FINISHED'")
    List<Game> findFinishedGamesByGameweek(@Param("gameweek") Gameweek gameweek);

    @Query("SELECT g FROM Game g WHERE g.status = 'FINISHED' AND g.homeScore IS NOT NULL AND g.awayScore IS NOT NULL")
    List<Game> findGamesWithResults();

    @Query("SELECT COUNT(g) FROM Game g WHERE g.gameweek = :gameweek")
    long countByGameweek(@Param("gameweek") Gameweek gameweek);

    @Query("SELECT COUNT(g) FROM Game g WHERE g.gameweek = :gameweek AND g.status = 'FINISHED'")
    long countFinishedByGameweek(@Param("gameweek") Gameweek gameweek);

    @Query("SELECT g FROM Game g WHERE g.status = 'FINISHED' AND g.isResultVerified = false ORDER BY g.kickoffTime")
    List<Game> findFinishedGamesAwaitingVerification();

    @Query("SELECT g FROM Game g WHERE g.status = 'FINISHED' AND g.isResultVerified = true AND g.isPointsCalculated = false ORDER BY g.kickoffTime")
    List<Game> findVerifiedGamesAwaitingPointsCalculation();

    @Query("SELECT g FROM Game g WHERE g.isResultVerified = true AND g.verifiedBy = :admin ORDER BY g.verifiedAt DESC")
    List<Game> findGamesVerifiedByAdmin(@Param("admin") Player admin);

    @Query("SELECT COUNT(g) FROM Game g WHERE g.status = 'FINISHED' AND g.isResultVerified = false")
    long countUnverifiedFinishedGames();

    @Query("SELECT COUNT(g) FROM Game g WHERE g.status = 'FINISHED' AND g.isResultVerified = true AND g.isPointsCalculated = false")
    long countVerifiedGamesAwaitingCalculation();

    // Additional method for tests
    List<Game> findByStatusAndIsResultVerified(Game.GameStatus status, boolean isResultVerified);
}