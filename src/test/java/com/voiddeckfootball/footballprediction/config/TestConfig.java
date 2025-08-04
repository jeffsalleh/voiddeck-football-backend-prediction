package com.voiddeckfootball.footballprediction.config;

import com.voiddeckfootball.footballprediction.security.JwtTokenProvider;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

@TestConfiguration
public class TestConfig {

    @Bean
    @Primary
    public Clock testClock() {
        // Fixed time for predictable tests
        return Clock.fixed(Instant.parse("2024-04-06T10:00:00Z"), ZoneOffset.UTC);
    }

    @Bean
    @Primary
    public JwtTokenProvider testJwtTokenProvider() {
        // 512-bit key (64 characters) for HS512 algorithm
        return new JwtTokenProvider("dGVzdFNlY3JldEtleVRoYXRJc0F0TGVhc3Q2NENoYXJhY3RlcnNMb25nRm9ySFM1MTJBbGdvcml0aG0xMjM0NTY3ODkhIQ==", 3600000);
    }

    @Bean
    @Primary
    public PasswordEncoder testPasswordEncoder() {
        // Use faster encoding for tests
        return new BCryptPasswordEncoder(4); // Lower strength for faster tests
    }
}