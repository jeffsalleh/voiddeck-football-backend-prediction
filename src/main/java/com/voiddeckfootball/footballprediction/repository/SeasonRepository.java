package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeasonRepository extends JpaRepository<Season, Long> {

    Optional<Season> findByIsActiveTrue();

    List<Season> findAllByOrderByStartDateDesc();

    @Query("SELECT s FROM Season s WHERE s.startDate <= :date AND s.endDate >= :date")
    List<Season> findSeasonsActiveOnDate(LocalDate date);

    @Query("SELECT s FROM Season s WHERE s.isActive = true AND s.startDate <= CURRENT_DATE AND s.endDate >= CURRENT_DATE")
    Optional<Season> findCurrentActiveSeason();

    boolean existsByName(String name);

    @Query("SELECT COUNT(s) FROM Season s WHERE s.isActive = true")
    long countActiveSeasons();
}