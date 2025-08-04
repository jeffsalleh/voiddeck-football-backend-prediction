package com.voiddeckfootball.footballprediction.service;

import com.voiddeckfootball.footballprediction.dto.JwtAuthenticationResponse;
import com.voiddeckfootball.footballprediction.dto.LoginRequest;
import com.voiddeckfootball.footballprediction.dto.SignUpRequest;
import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.repository.PlayerRepository;
import com.voiddeckfootball.footballprediction.security.JwtTokenProvider;
import com.voiddeckfootball.footballprediction.util.TestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private Player testPlayer;
    private LoginRequest loginRequest;
    private SignUpRequest signUpRequest;

    @BeforeEach
    void setUp() {
        testPlayer = TestDataBuilder.player()
            .username("testuser")
            .email("test@example.com")
            .build();
        testPlayer.setId(1L);

        loginRequest = new LoginRequest("testuser", "password123");
        signUpRequest = new SignUpRequest("newuser", "new@example.com", 
                                        "New", "User", "password123");
    }

    @Test
    @DisplayName("Should authenticate user successfully with valid credentials")
    void authenticateUser_ValidCredentials_ReturnsToken() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(passwordEncoder.matches("password123", testPlayer.getPasswordHash())).thenReturn(true);
        when(tokenProvider.generateToken(any(Authentication.class))).thenReturn("jwt-token");

        // When
        JwtAuthenticationResponse response = authService.authenticateUser(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.accessToken());
        assertEquals("testuser", response.username());
        assertEquals("test@example.com", response.email());
        assertEquals("USER", response.role());
        
        verify(playerRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("password123", testPlayer.getPasswordHash());
        verify(tokenProvider).generateToken(any(Authentication.class));
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void authenticateUser_UserNotFound_ThrowsException() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.authenticateUser(loginRequest));
        assertEquals("Invalid username or password", exception.getMessage());
        
        verify(playerRepository).findByUsername("testuser");
        verifyNoInteractions(passwordEncoder, tokenProvider);
    }

    @Test
    @DisplayName("Should throw exception when password is invalid")
    void authenticateUser_InvalidPassword_ThrowsException() {
        // Given
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));
        when(passwordEncoder.matches("password123", testPlayer.getPasswordHash())).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.authenticateUser(loginRequest));
        assertEquals("Invalid username or password", exception.getMessage());
        
        verify(playerRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("password123", testPlayer.getPasswordHash());
        verifyNoInteractions(tokenProvider);
    }

    @Test
    @DisplayName("Should throw exception when user account is disabled")
    void authenticateUser_DisabledAccount_ThrowsException() {
        // Given
        testPlayer.setIsActive(false);
        when(playerRepository.findByUsername("testuser")).thenReturn(Optional.of(testPlayer));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.authenticateUser(loginRequest));
        assertEquals("User account is disabled", exception.getMessage());
        
        verify(playerRepository).findByUsername("testuser");
        verifyNoInteractions(passwordEncoder, tokenProvider);
    }

    @Test
    @DisplayName("Should register new user successfully")
    void registerUser_ValidData_ReturnsToken() {
        // Given
        when(playerRepository.existsByUsername("newuser")).thenReturn(false);
        when(playerRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(playerRepository.save(any(Player.class))).thenReturn(testPlayer);
        when(tokenProvider.generateToken(any(Authentication.class))).thenReturn("jwt-token");

        // When
        JwtAuthenticationResponse response = authService.registerUser(signUpRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.accessToken());
        
        verify(playerRepository).existsByUsername("newuser");
        verify(playerRepository).existsByEmail("new@example.com");
        verify(passwordEncoder).encode("password123");
        verify(playerRepository).save(any(Player.class));
        verify(tokenProvider).generateToken(any(Authentication.class));
    }

    @Test
    @DisplayName("Should throw exception when username already exists")
    void registerUser_UsernameExists_ThrowsException() {
        // Given
        when(playerRepository.existsByUsername("newuser")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.registerUser(signUpRequest));
        assertEquals("Username is already taken!", exception.getMessage());
        
        verify(playerRepository).existsByUsername("newuser");
        verifyNoMoreInteractions(playerRepository);
        verifyNoInteractions(passwordEncoder, tokenProvider);
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void registerUser_EmailExists_ThrowsException() {
        // Given
        when(playerRepository.existsByUsername("newuser")).thenReturn(false);
        when(playerRepository.existsByEmail("new@example.com")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.registerUser(signUpRequest));
        assertEquals("Email is already in use!", exception.getMessage());
        
        verify(playerRepository).existsByUsername("newuser");
        verify(playerRepository).existsByEmail("new@example.com");
        verifyNoInteractions(passwordEncoder, tokenProvider);
    }

    @Test
    @DisplayName("Should check username availability correctly")
    void isUsernameAvailable_ChecksRepository() {
        // Given
        when(playerRepository.existsByUsername("available")).thenReturn(false);
        when(playerRepository.existsByUsername("taken")).thenReturn(true);

        // When & Then
        assertTrue(authService.isUsernameAvailable("available"));
        assertFalse(authService.isUsernameAvailable("taken"));
        
        verify(playerRepository).existsByUsername("available");
        verify(playerRepository).existsByUsername("taken");
    }

    @Test
    @DisplayName("Should check email availability correctly")
    void isEmailAvailable_ChecksRepository() {
        // Given
        when(playerRepository.existsByEmail("available@example.com")).thenReturn(false);
        when(playerRepository.existsByEmail("taken@example.com")).thenReturn(true);

        // When & Then
        assertTrue(authService.isEmailAvailable("available@example.com"));
        assertFalse(authService.isEmailAvailable("taken@example.com"));
        
        verify(playerRepository).existsByEmail("available@example.com");
        verify(playerRepository).existsByEmail("taken@example.com");
    }
}