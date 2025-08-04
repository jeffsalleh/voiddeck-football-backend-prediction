package com.voiddeckfootball.footballprediction.repository;

import com.voiddeckfootball.footballprediction.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByUsername(String username);

    Optional<Player> findByEmail(String email);

    List<Player> findByIsActiveTrue();

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT p FROM Player p WHERE p.isActive = true ORDER BY p.username")
    List<Player> findAllActivePlayers();

    @Query("SELECT COUNT(p) FROM Player p WHERE p.isActive = true")
    long countActivePlayers();

    @Query("SELECT p FROM Player p WHERE p.role = :role AND p.isActive = true")
    List<Player> findByRoleAndIsActiveTrue(@Param("role") Player.PlayerRole role);
}