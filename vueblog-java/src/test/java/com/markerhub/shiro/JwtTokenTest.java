package com.markerhub.shiro;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtTokenTest {

    @Test
    void principalAndCredentialsAreTheJwt() {
        JwtToken token = new JwtToken("jwt-value");

        assertEquals("jwt-value", token.getPrincipal());
        assertEquals("jwt-value", token.getCredentials());
    }

    @Test
    void nullJwtIsPreserved() {
        JwtToken token = new JwtToken(null);

        assertNull(token.getPrincipal());
        assertNull(token.getCredentials());
    }
}
