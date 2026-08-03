package com.markerhub.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        jwtUtils.setSecret("f4e2e52034348f86b67cde581c0f9eb5");
        jwtUtils.setExpire(604800);
        jwtUtils.setHeader("Authorization");
    }

    @Test
    void generatedTokenCarriesUserIdAsSubject() {
        String token = jwtUtils.generateToken(15L);

        Claims claims = jwtUtils.getClaimByToken(token);
        assertNotNull(claims);
        assertEquals("15", claims.getSubject());
    }

    @Test
    void generatedTokenExpiresAfterConfiguredExpire() {
        Date before = new Date();
        String token = jwtUtils.generateToken(1L);

        Claims claims = jwtUtils.getClaimByToken(token);
        long expectedExpire = before.getTime() + 604800 * 1000L;
        // jwt stores seconds precision, allow a small tolerance
        assertTrue(Math.abs(claims.getExpiration().getTime() - expectedExpire) < 5000);
        assertFalse(jwtUtils.isTokenExpired(claims.getExpiration()));
    }

    @Test
    void getClaimByTokenReturnsNullForMalformedToken() {
        assertNull(jwtUtils.getClaimByToken("not-a-jwt"));
    }

    @Test
    void getClaimByTokenReturnsNullWhenSignedWithAnotherSecret() {
        String token = jwtUtils.generateToken(1L);

        JwtUtils other = new JwtUtils();
        other.setSecret("another-secret");
        other.setExpire(604800);

        assertNull(other.getClaimByToken(token));
    }

    @Test
    void getClaimByTokenReturnsNullForExpiredToken() {
        JwtUtils shortLived = new JwtUtils();
        shortLived.setSecret("f4e2e52034348f86b67cde581c0f9eb5");
        shortLived.setExpire(-60);

        assertNull(shortLived.getClaimByToken(shortLived.generateToken(1L)));
    }

    @Test
    void isTokenExpiredComparesAgainstNow() {
        assertTrue(jwtUtils.isTokenExpired(new Date(System.currentTimeMillis() - 1000)));
        assertFalse(jwtUtils.isTokenExpired(new Date(System.currentTimeMillis() + 60_000)));
    }
}
