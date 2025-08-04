package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.entity.PlayerGameweekStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerGameweekStatsRepository extends JpaRepository<PlayerGameweekStats, Long> {

    Optional<PlayerGameweekStats> findByPlayerAndGameweek(Player player, Gameweek gameweek);

    List<PlayerGameweekStats> findByPlayer(Player player);

    List<PlayerGameweekStats> findByGameweek(Gameweek gameweek);

    @Query("SELECT pgs FROM PlayerGameweekStats pgs WHERE pgs.gameweek = :gameweek ORDER BY pgs.points DESC, pgs.correctResults DESC, pgs.exactScores DESC")
    List<PlayerGameweekStats> findByGameweekOrderByPointsDesc(@Param("gameweek") Gameweek gameweek);

    @Query("SELECT pgs FROM PlayerGameweekStats pgs WHERE pgs.player = :player ORDER BY pgs.gameweek.weekNumber DESC")
    List<PlayerGameweekStats> findByPlayerOrderByWeekDesc(@Param("player") Player player);

    @Query("SELECT pgs FROM PlayerGameweekStats pgs WHERE pgs.gameweek.season.isActive = true AND pgs.player = :player ORDER BY pgs.gameweek.weekNumber")
    List<PlayerGameweekStats> findByPlayerInActiveSeason(@Param("player") Player player);

    @Query("SELECT pgs FROM PlayerGameweekStats pgs WHERE pgs.gameweek.season.isActive = true ORDER BY pgs.gameweek.weekNumber, pgs.points DESC")
    List<PlayerGameweekStats> findAllInActiveSeasonOrderByWeekAndPoints();

    @Query("SELECT MAX(pgs.points) FROM PlayerGameweekStats pgs WHERE pgs.player = :player")
    Integer findMaxPointsByPlayer(@Param("player") Player player);

    @Query("SELECT AVG(pgs.points) FROM PlayerGameweekStats pgs WHERE pgs.player = :player")
    Double findAveragePointsByPlayer(@Param("player") Player player);

    @Query("SELECT COUNT(pgs) FROM PlayerGameweekStats pgs WHERE pgs.gameweek = :gameweek")
    long countByGameweek(@Param("gameweek") Gameweek gameweek);

    @Query("SELECT pgs FROM PlayerGameweekStats pgs WHERE pgs.gameweek = :gameweek AND pgs.weeklyRank <= :rank")
    List<PlayerGameweekStats> findTopRankedInGameweek(@Param("gameweek") Gameweek gameweek, @Param("rank") Integer rank);

    boolean existsByPlayerAndGameweek(Player player, Gameweek gameweek);
}