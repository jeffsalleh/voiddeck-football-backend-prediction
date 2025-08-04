package com.voiddeckfootball.footballprediction.dto;

import com.voiddeckfootball.footballprediction.entity.Player;

import java.time.LocalDateTime;

public record PlayerResponse(
    Long playerId,
    String username,
    String email,
    String firstName,
    String lastName,
    String fullName,
    Boolean isActive,
    Player.PlayerRole role,
    LocalDateTime joinDate
) {
    public static PlayerResponse fromPlayer(Player player) {
        return new PlayerResponse(
            player.getId(),
            player.getUsername(),
            player.getEmail(),
            player.getFirstName(),
            player.getLastName(),
            player.getFullName(),
            player.getIsActive(),
            player.getRole(),
            player.getCreatedAt()
        );
    }
}