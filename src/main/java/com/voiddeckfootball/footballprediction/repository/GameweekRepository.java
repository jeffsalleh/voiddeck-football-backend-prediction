package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Gameweek;
import com.voiddeckfootball.footballprediction.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface GameweekRepository extends JpaRepository<Gameweek, Long> {

    List<Gameweek> findBySeasonOrderByWeekNumber(Season season);

    Optional<Gameweek> findBySeasonAndWeekNumber(Season season, Integer weekNumber);

    Optional<Gameweek> findByIsActiveTrue();

    @Query("SELECT g FROM Gameweek g WHERE g.season = :season AND g.startDate <= :date AND g.endDate >= :date")
    Optional<Gameweek> findBySeasonAndActiveOnDate(@Param("season") Season season, @Param("date") LocalDateTime date);

    @Query("SELECT g FROM Gameweek g WHERE g.isActive = true AND g.startDate <= CURRENT_TIMESTAMP AND g.endDate >= CURRENT_TIMESTAMP")
    Optional<Gameweek> findCurrentActiveGameweek();

    @Query("SELECT g FROM Gameweek g WHERE g.season.isActive = true ORDER BY g.weekNumber")
    List<Gameweek> findAllInActiveSeason();

    @Query("SELECT g FROM Gameweek g WHERE g.season = :season AND g.endDate < CURRENT_TIMESTAMP ORDER BY g.weekNumber DESC")
    List<Gameweek> findCompletedGameweeks(@Param("season") Season season);

    @Query("SELECT g FROM Gameweek g WHERE g.season = :season AND g.startDate > CURRENT_TIMESTAMP ORDER BY g.weekNumber")
    List<Gameweek> findUpcomingGameweeks(@Param("season") Season season);
}