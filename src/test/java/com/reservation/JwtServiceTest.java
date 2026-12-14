package com.reservation;

import com.reservation.entity.Role;
import com.reservation.entity.User;
import com.reservation.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the JWT issuing/validation rules used by the REST API.
 * No Spring context is required, so this runs fast and needs no database.
 */
class JwtServiceTest {

    private static final String SECRET =
        "test-secret-key-that-is-at-least-32-bytes-long-for-hs256";

    private final JwtService jwtService = new JwtService(SECRET, 60_000L);

    private User user() {
        User u = new User("Sam Player", "sam@example.com", "irrelevant", Role.USER);
        u.setId(7L);
        return u;
    }

    private UserDetails userDetails() {
        return new org.springframework.security.core.userdetails.User(
            "sam@example.com", "irrelevant",
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void tokenContainsSubjectAndCustomClaims() {
        String token = jwtService.generateToken(user());

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length, "token should have three JWT segments");

        Claims claims = jwtService.parseClaims(token);
        assertEquals("sam@example.com", claims.getSubject());
        assertEquals("Sam Player", claims.get("name"));
        assertEquals("USER", claims.get("role"));
        assertEquals(7, ((Number) claims.get("uid")).intValue());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    void tokenIsValidForMatchingUserAndReportsExpirySeconds() {
        String token = jwtService.generateToken(user());

        assertTrue(jwtService.isTokenValid(token, userDetails()));
        assertEquals("sam@example.com", jwtService.extractUsername(token));
        assertEquals(60, jwtService.getExpirationSeconds());
    }

    @Test
    void tokenIsRejectedForAnotherUser() {
        String token = jwtService.generateToken(user());
        UserDetails someoneElse = new org.springframework.security.core.userdetails.User(
            "other@example.com", "irrelevant",
            List.of(new SimpleGrantedAuthority("ROLE_USER")));

        assertFalse(jwtService.isTokenValid(token, someoneElse));
    }

    @Test
    void tamperedTokenFailsSignatureVerification() {
        String token = jwtService.generateToken(user());
        String tampered = token.substring(0, token.length() - 2) + "ab";

        assertThrows(JwtException.class, () -> jwtService.parseClaims(tampered));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -1_000L);
        String expired = shortLived.generateToken(user());

        assertThrows(JwtException.class, () -> shortLived.parseClaims(expired));
    }

    @Test
    void tokenSignedWithDifferentSecretIsRejected() {
        JwtService other = new JwtService(
            "another-secret-key-that-is-at-least-32-bytes-long!!", 60_000L);
        String foreignToken = other.generateToken(user());

        assertThrows(JwtException.class, () -> jwtService.parseClaims(foreignToken));
    }
}
