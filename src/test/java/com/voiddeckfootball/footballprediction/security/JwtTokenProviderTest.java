package com.voiddeckfootball.footballprediction.security;

import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.util.TestDataBuilder;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JwtTokenProvider Tests")
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private UserPrincipal userPrincipal;
    // Use a fixed secure key for HS512 (base64 encoded)
    private final String jwtSecret = "dGVzdFNlY3JldEtleVRoYXRJc0F0TGVhc3Q2NENoYXJhY3RlcnNMb25nRm9ySFM1MTJBbGdvcml0aG0xMjM0NTY3ODkhIQ==";
    private final int jwtExpiration = 86400000; // 24 hours
    private final SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(jwtSecret, jwtExpiration);
        
        Player testPlayer = TestDataBuilder.player()
            .username("testuser")
            .email("test@example.com")
            .build();
        testPlayer.setId(1L);
        
        userPrincipal = UserPrincipal.create(testPlayer);
    }

    @Test
    @DisplayName("Should generate valid JWT token")
    void generateToken_ValidUserPrincipal_ReturnsValidToken() {
        // When
        String token = jwtTokenProvider.generateToken(userPrincipal);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts separated by dots
    }

    @Test
    @DisplayName("Should extract username from token")
    void getUsernameFromToken_ValidToken_ReturnsUsername() {
        // Given
        String token = jwtTokenProvider.generateToken(userPrincipal);

        // When
        String username = jwtTokenProvider.getUsernameFromToken(token);

        // Then
        assertThat(username).isEqualTo("testuser");
    }

    @Test
    @DisplayName("Should extract user ID from token")
    void getUserIdFromToken_ValidToken_ReturnsUserId() {
        // Given
        String token = jwtTokenProvider.generateToken(userPrincipal);

        // When
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        // Then
        assertThat(userId).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should validate valid token")
    void validateToken_ValidToken_ReturnsTrue() {
        // Given
        String token = jwtTokenProvider.generateToken(userPrincipal);

        // When
        boolean isValid = jwtTokenProvider.validateToken(token);

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should reject invalid token")
    void validateToken_InvalidToken_ReturnsFalse() {
        // Given
        String invalidToken = "invalid.jwt.token";

        // When
        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should reject null token")
    void validateToken_NullToken_ReturnsFalse() {
        // When
        boolean isValid = jwtTokenProvider.validateToken(null);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should reject empty token")
    void validateToken_EmptyToken_ReturnsFalse() {
        // When
        boolean isValid = jwtTokenProvider.validateToken("");

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should create token with correct expiration time")
    void generateToken_ValidUserPrincipal_HasCorrectExpiration() {
        // Given
        long beforeGeneration = System.currentTimeMillis();
        
        // When
        String token = jwtTokenProvider.generateToken(userPrincipal);
        
        // Then
        Claims claims = Jwts.parser()
            .setSigningKey(key)
            .parseClaimsJws(token)
            .getBody();
            
        Date expiration = claims.getExpiration();
        long expectedExpiration = beforeGeneration + jwtExpiration;
        
        // Allow some tolerance for execution time
        assertThat(expiration.getTime()).isBetween(expectedExpiration - 1000, expectedExpiration + 1000);
    }

    @Test
    @DisplayName("Should include correct claims in token")
    void generateToken_ValidUserPrincipal_IncludesCorrectClaims() {
        // When
        String token = jwtTokenProvider.generateToken(userPrincipal);

        // Then
        Claims claims = Jwts.parser()
            .setSigningKey(key)
            .parseClaimsJws(token)
            .getBody();

        assertThat(claims.getSubject()).isEqualTo("testuser");
        assertThat(claims.get("userId", Long.class)).isEqualTo(1L);
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
    }

    @Test
    @DisplayName("Should create authentication from token")
    void getAuthenticationFromToken_ValidToken_ReturnsAuthentication() {
        // Given
        String token = jwtTokenProvider.generateToken(userPrincipal);

        // When
        Authentication authentication = jwtTokenProvider.getAuthenticationFromToken(token);

        // Then
        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("testuser");
        assertThat(authentication.getAuthorities())
            .hasSize(1)
            .extracting("authority")
            .contains("ROLE_USER");
        assertThat(authentication.isAuthenticated()).isTrue();
    }

    @Test
    @DisplayName("Should handle admin user correctly")
    void generateToken_AdminUser_IncludesAdminRole() {
        // Given
        Player adminPlayer = TestDataBuilder.player()
            .username("admin")
            .email("admin@example.com")
            .admin()
            .build();
        adminPlayer.setId(2L);
        
        UserPrincipal adminPrincipal = UserPrincipal.create(adminPlayer);
        
        // When
        String token = jwtTokenProvider.generateToken(adminPrincipal);
        Authentication authentication = jwtTokenProvider.getAuthenticationFromToken(token);

        // Then
        assertThat(authentication.getAuthorities())
            .hasSize(1)
            .extracting("authority")
            .contains("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Should reject expired token")
    void validateToken_ExpiredToken_ReturnsFalse() {
        // Given - Create a token provider with very short expiration
        JwtTokenProvider shortExpirationProvider = new JwtTokenProvider(jwtSecret, 1); // 1ms expiration
        String token = shortExpirationProvider.generateToken(userPrincipal);
        
        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // When
        boolean isValid = shortExpirationProvider.validateToken(token);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should handle malformed token gracefully")
    void validateToken_MalformedToken_ReturnsFalse() {
        // Given
        String malformedToken = "not.a.valid.jwt.token.format";

        // When
        boolean isValid = jwtTokenProvider.validateToken(malformedToken);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should generate different tokens for different users")
    void generateToken_DifferentUsers_GeneratesDifferentTokens() {
        // Given
        Player anotherPlayer = TestDataBuilder.player()
            .username("anotheruser")
            .email("another@example.com")
            .build();
        anotherPlayer.setId(2L);
        
        UserPrincipal anotherPrincipal = UserPrincipal.create(anotherPlayer);

        // When
        String token1 = jwtTokenProvider.generateToken(userPrincipal);
        String token2 = jwtTokenProvider.generateToken(anotherPrincipal);

        // Then
        assertThat(token1).isNotEqualTo(token2);
        assertThat(jwtTokenProvider.getUsernameFromToken(token1)).isEqualTo("testuser");
        assertThat(jwtTokenProvider.getUsernameFromToken(token2)).isEqualTo("anotheruser");
    }
}