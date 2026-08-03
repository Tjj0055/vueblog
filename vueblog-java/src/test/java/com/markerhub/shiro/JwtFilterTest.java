package com.markerhub.shiro;

import cn.hutool.json.JSONUtil;
import com.markerhub.common.lang.Result;
import com.markerhub.util.JwtUtils;
import io.jsonwebtoken.Claims;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.ExpiredCredentialsException;
import org.apache.shiro.authc.UnknownAccountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtFilterTest {

    private JwtFilter jwtFilter;
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtFilter = new JwtFilter();
        jwtUtils = mock(JwtUtils.class);
        jwtFilter.jwtUtils = jwtUtils;
    }

    @Test
    void createTokenReturnsNullWithoutAuthorizationHeader() throws Exception {
        assertNull(jwtFilter.createToken(new MockHttpServletRequest(), new MockHttpServletResponse()));
    }

    @Test
    void createTokenWrapsAuthorizationHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "jwt-value");

        AuthenticationToken token = jwtFilter.createToken(request, new MockHttpServletResponse());

        assertEquals("jwt-value", token.getPrincipal());
    }

    @Test
    void accessIsAllowedForAnonymousRequests() throws Exception {
        assertTrue(jwtFilter.onAccessDenied(new MockHttpServletRequest(), new MockHttpServletResponse()));
    }

    @Test
    void invalidTokenIsRejected() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "jwt-value");
        when(jwtUtils.getClaimByToken("jwt-value")).thenReturn(null);

        ExpiredCredentialsException e = assertThrows(ExpiredCredentialsException.class,
                () -> jwtFilter.onAccessDenied(request, new MockHttpServletResponse()));
        assertEquals("token已失效，请重新登录", e.getMessage());
    }

    @Test
    void expiredTokenIsRejected() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "jwt-value");
        Claims claims = mock(Claims.class);
        Date expiration = new Date(System.currentTimeMillis() - 1000);
        when(claims.getExpiration()).thenReturn(expiration);
        when(jwtUtils.getClaimByToken("jwt-value")).thenReturn(claims);
        when(jwtUtils.isTokenExpired(expiration)).thenReturn(true);

        assertThrows(ExpiredCredentialsException.class,
                () -> jwtFilter.onAccessDenied(request, new MockHttpServletResponse()));
    }

    @Test
    void loginFailureWritesRootCauseAsJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setCharacterEncoding("UTF-8");

        boolean handled = jwtFilter.onLoginFailure(new JwtToken("jwt"),
                new org.apache.shiro.authc.AuthenticationException(new UnknownAccountException("账户不存在")),
                new MockHttpServletRequest(), response);

        assertFalse(handled);
        assertEquals(JSONUtil.toJsonStr(Result.fail("账户不存在")), response.getContentAsString());
    }

    @Test
    void preHandleShortCircuitsCorsPreflight() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/blogs");
        request.addHeader("Origin", "http://localhost:8080");
        request.addHeader("Access-Control-Request-Headers", "Authorization");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean proceed = jwtFilter.preHandle(request, response);

        assertFalse(proceed);
        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals("http://localhost:8080", response.getHeader("Access-control-Allow-Origin"));
        assertEquals("GET,POST,OPTIONS,PUT,DELETE", response.getHeader("Access-Control-Allow-Methods"));
        assertEquals("Authorization", response.getHeader("Access-Control-Allow-Headers"));
    }
}
