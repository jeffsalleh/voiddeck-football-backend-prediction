package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.entity.PlayerSeasonStats;
import com.voiddeckfootball.footballprediction.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerSeasonStatsRepository extends JpaRepository<PlayerSeasonStats, Long> {

    Optional<PlayerSeasonStats> findByPlayerAndSeason(Player player, Season season);

    List<PlayerSeasonStats> findByPlayer(Player player);

    List<PlayerSeasonStats> findBySeason(Season season);

    @Query("SELECT pss FROM PlayerSeasonStats pss WHERE pss.season = :season ORDER BY pss.totalPoints DESC, pss.averagePoints DESC")
    List<PlayerSeasonStats> findBySeasonOrderByPointsDesc(@Param("season") Season season);

    @Query("SELECT pss FROM PlayerSeasonStats pss WHERE pss.season.isActive = true ORDER BY pss.totalPoints DESC, pss.averagePoints DESC")
    List<PlayerSeasonStats> findActiveSeasonLeaderboard();

    @Query("SELECT pss FROM PlayerSeasonStats pss WHERE pss.player = :player ORDER BY pss.season.startDate DESC")
    List<PlayerSeasonStats> findByPlayerOrderBySeasonDesc(@Param("player") Player player);

    @Query("SELECT pss FROM PlayerSeasonStats pss WHERE pss.season.isActive = true AND pss.player = :player")
    Optional<PlayerSeasonStats> findByPlayerInActiveSeason(@Param("player") Player player);

    @Query("SELECT MAX(pss.totalPoints) FROM PlayerSeasonStats pss WHERE pss.season = :season")
    Integer findMaxPointsInSeason(@Param("season") Season season);

    @Query("SELECT AVG(pss.totalPoints) FROM PlayerSeasonStats pss WHERE pss.season = :season")
    Double findAveragePointsInSeason(@Param("season") Season season);

    @Query("SELECT pss FROM PlayerSeasonStats pss WHERE pss.season = :season AND pss.currentRank <= :rank")
    List<PlayerSeasonStats> findTopRankedInSeason(@Param("season") Season season, @Param("rank") Integer rank);

    @Query("SELECT COUNT(pss) FROM PlayerSeasonStats pss WHERE pss.season = :season")
    long countBySeason(@Param("season") Season season);

    @Query("SELECT pss FROM PlayerSeasonStats pss WHERE pss.season = :season AND pss.totalPoints > 0 ORDER BY pss.totalPoints DESC")
    List<PlayerSeasonStats> findActivePlayersInSeason(@Param("season") Season season);

    boolean existsByPlayerAndSeason(Player player, Season season);

    @Query("SELECT pss.currentRank FROM PlayerSeasonStats pss WHERE pss.player = :player AND pss.season.isActive = true")
    Optional<Integer> findCurrentRankByPlayer(@Param("player") Player player);
}