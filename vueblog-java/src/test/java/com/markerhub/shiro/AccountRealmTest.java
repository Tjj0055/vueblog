package com.markerhub.shiro;

import com.markerhub.entity.User;
import com.markerhub.service.UserService;
import com.markerhub.util.JwtUtils;
import io.jsonwebtoken.Claims;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.LockedAccountException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AccountRealmTest {

    private AccountRealm accountRealm;
    private JwtUtils jwtUtils;
    private UserService userService;

    @BeforeEach
    void setUp() {
        accountRealm = new AccountRealm();
        jwtUtils = mock(JwtUtils.class);
        userService = mock(UserService.class);
        accountRealm.jwtUtils = jwtUtils;
        accountRealm.userService = userService;
    }

    private void stubSubject(String jwt, String userId) {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(userId);
        when(jwtUtils.getClaimByToken(jwt)).thenReturn(claims);
    }

    @Test
    void supportsOnlyJwtToken() {
        assertTrue(accountRealm.supports(new JwtToken("jwt")));
        assertFalse(accountRealm.supports(new UsernamePasswordToken("a", "b")));
    }

    @Test
    void authorizationInfoIsNotUsed() {
        assertNull(accountRealm.doGetAuthorizationInfo(null));
    }

    @Test
    void authenticationCopiesUserIntoProfile() {
        stubSubject("jwt", "3");
        User user = new User().setId(3L).setUsername("markerhub")
                .setAvatar("avatar.png").setEmail("mh@qq.com")
                .setPassword("secret").setStatus(0);
        when(userService.getById(3L)).thenReturn(user);

        AuthenticationInfo info = accountRealm.doGetAuthenticationInfo(new JwtToken("jwt"));

        AccountProfile profile = (AccountProfile) info.getPrincipals().getPrimaryPrincipal();
        assertEquals(3L, profile.getId());
        assertEquals("markerhub", profile.getUsername());
        assertEquals("avatar.png", profile.getAvatar());
        assertEquals("mh@qq.com", profile.getEmail());
        assertEquals("jwt", info.getCredentials());
    }

    @Test
    void unknownUserIsRejected() {
        stubSubject("jwt", "3");
        when(userService.getById(3L)).thenReturn(null);

        UnknownAccountException e = assertThrows(UnknownAccountException.class,
                () -> accountRealm.doGetAuthenticationInfo(new JwtToken("jwt")));
        assertEquals("账户不存在", e.getMessage());
    }

    @Test
    void lockedUserIsRejected() {
        stubSubject("jwt", "3");
        when(userService.getById(3L)).thenReturn(new User().setId(3L).setStatus(-1));

        LockedAccountException e = assertThrows(LockedAccountException.class,
                () -> accountRealm.doGetAuthenticationInfo(new JwtToken("jwt")));
        assertEquals("账户已被锁定", e.getMessage());
    }
}
