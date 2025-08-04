package com.voiddeckfootball.footballprediction.service;

import com.voiddeckfootball.footballprediction.dto.JwtAuthenticationResponse;
import com.voiddeckfootball.footballprediction.dto.LoginRequest;
import com.voiddeckfootball.footballprediction.dto.SignUpRequest;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.repository.PlayerRepository;
import com.voiddeckfootball.footballprediction.security.JwtTokenProvider;
import com.voiddeckfootball.footballprediction.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(AuthenticationManager authenticationManager,
                      PlayerRepository playerRepository,
                      PasswordEncoder passwordEncoder,
                      JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest) {
        Player player = playerRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!player.getIsActive()) {
            throw new RuntimeException("User account is disabled");
        }

        // Verify password
        if (player.getPasswordHash() == null || 
            !passwordEncoder.matches(loginRequest.password(), player.getPasswordHash())) {
            throw new RuntimeException("Invalid username or password");
        }

        // Create authentication token
        UserPrincipal userPrincipal = UserPrincipal.create(player);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());

        String jwt = tokenProvider.generateToken(authentication);

        return new JwtAuthenticationResponse(
            jwt,
            86400000L, // 24 hours in milliseconds
            player.getUsername(),
            player.getEmail(),
            player.getRole().toString()
        );
    }

    public JwtAuthenticationResponse registerUser(SignUpRequest signUpRequest) {
        // Check if username exists
        if (playerRepository.existsByUsername(signUpRequest.username())) {
            throw new RuntimeException("Username is already taken!");
        }

        // Check if email exists
        if (playerRepository.existsByEmail(signUpRequest.email())) {
            throw new RuntimeException("Email is already in use!");
        }

        // Create new player
        Player player = new Player();
        player.setUsername(signUpRequest.username());
        player.setEmail(signUpRequest.email());
        player.setFirstName(signUpRequest.firstName());
        player.setLastName(signUpRequest.lastName());
        player.setPasswordHash(passwordEncoder.encode(signUpRequest.password()));
        player.setIsActive(true);
        player.setRole(Player.PlayerRole.USER);

        Player savedPlayer = playerRepository.save(player);

        // Create authentication response
        UserPrincipal userPrincipal = UserPrincipal.create(savedPlayer);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());

        String jwt = tokenProvider.generateToken(authentication);

        return new JwtAuthenticationResponse(
            jwt,
            86400000L, // 24 hours in milliseconds
            savedPlayer.getUsername(),
            savedPlayer.getEmail(),
            savedPlayer.getRole().toString()
        );
    }

    @Transactional(readOnly = true)
    public boolean isUsernameAvailable(String username) {
        return !playerRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !playerRepository.existsByEmail(email);
    }
}