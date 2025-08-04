package com.voiddeckfootball.footballprediction.util;

import com.voiddeckfootball.footballprediction.entity.Player;
import com.voiddeckfootball.footballprediction.security.UserPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Utility class for setting up security context in tests
 */
public class TestSecurityUtils {

    public static void authenticateAs(Player player) {
        UserPrincipal userPrincipal = UserPrincipal.create(player);
        Authentication auth = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    public static void authenticateAsUser(String username) {
        Player player = TestDataBuilder.player()
            .username(username)
            .email(username + "@example.com")
            .build();
        player.setId(1L);
        authenticateAs(player);
    }

    public static void authenticateAsAdmin() {
        Player admin = TestDataBuilder.player()
            .username("admin")
            .email("admin@example.com")
            .admin()
            .build();
        admin.setId(1L);
        authenticateAs(admin);
    }

    public static void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Retention(RetentionPolicy.RUNTIME)
    public @interface WithMockUser {
        String username() default "testuser";
        String role() default "USER";
    }

    @Retention(RetentionPolicy.RUNTIME)
    public @interface WithMockAdmin {
        String username() default "admin";
    }

    public static class WithMockUserSecurityContextFactory 
            implements WithSecurityContextFactory<WithMockUser> {
        
        @Override
        public SecurityContext createSecurityContext(WithMockUser annotation) {
            Player player = TestDataBuilder.player()
                .username(annotation.username())
                .email(annotation.username() + "@example.com")
                .build();
            
            if ("ADMIN".equals(annotation.role())) {
                player.setRole(Player.PlayerRole.ADMIN);
            }
            
            player.setId(1L);
            
            UserPrincipal userPrincipal = UserPrincipal.create(player);
            Authentication auth = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, userPrincipal.getAuthorities());
            
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            return context;
        }
    }

    public static class WithMockAdminSecurityContextFactory 
            implements WithSecurityContextFactory<WithMockAdmin> {
        
        @Override
        public SecurityContext createSecurityContext(WithMockAdmin annotation) {
            Player admin = TestDataBuilder.player()
                .username(annotation.username())
                .email(annotation.username() + "@example.com")
                .admin()
                .build();
            admin.setId(1L);
            
            UserPrincipal userPrincipal = UserPrincipal.create(admin);
            Authentication auth = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, userPrincipal.getAuthorities());
            
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            return context;
        }
    }
}