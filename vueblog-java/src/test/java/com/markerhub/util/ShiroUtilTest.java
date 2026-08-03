package com.markerhub.util;

import com.markerhub.shiro.AccountProfile;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShiroUtilTest {

    @AfterEach
    void tearDown() {
        ThreadContext.unbindSubject();
    }

    @Test
    void getProfileReturnsBoundPrincipal() {
        AccountProfile profile = new AccountProfile();
        profile.setId(1L);
        Subject subject = mock(Subject.class);
        when(subject.getPrincipal()).thenReturn(profile);
        ThreadContext.bind(subject);

        assertSame(profile, ShiroUtil.getProfile());
    }

    @Test
    void getProfileReturnsNullWhenNotAuthenticated() {
        Subject subject = mock(Subject.class);
        when(subject.getPrincipal()).thenReturn(null);
        ThreadContext.bind(subject);

        assertNull(ShiroUtil.getProfile());
    }
}
