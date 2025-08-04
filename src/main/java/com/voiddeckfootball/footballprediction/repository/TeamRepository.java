package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    Optional<Team> findByName(String name);

    Optional<Team> findByExternalId(String externalId);

    List<Team> findByLeague(String league);

    List<Team> findByCountry(String country);

    @Query("SELECT t FROM Team t WHERE t.league = :league ORDER BY t.name")
    List<Team> findByLeagueOrderByName(@Param("league") String league);

    @Query("SELECT DISTINCT t.league FROM Team t WHERE t.league IS NOT NULL ORDER BY t.league")
    List<String> findDistinctLeagues();

    @Query("SELECT DISTINCT t.country FROM Team t WHERE t.country IS NOT NULL ORDER BY t.country")
    List<String> findDistinctCountries();

    boolean existsByName(String name);

    boolean existsByExternalId(String externalId);

    @Query("SELECT COUNT(t) FROM Team t WHERE t.league = :league")
    long countByLeague(@Param("league") String league);
}