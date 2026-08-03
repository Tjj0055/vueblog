package com.markerhub.controller;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.markerhub.common.dto.LoginDto;
import com.markerhub.common.lang.Result;
import com.markerhub.entity.User;
import com.markerhub.service.UserService;
import com.markerhub.util.JwtUtils;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountControllerTest {

    private AccountController accountController;
    private UserService userService;
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        accountController = new AccountController();
        userService = mock(UserService.class);
        jwtUtils = mock(JwtUtils.class);
        accountController.userService = userService;
        accountController.jwtUtils = jwtUtils;
    }

    @AfterEach
    void tearDown() {
        ThreadContext.unbindSubject();
    }

    private LoginDto loginDto(String username, String password) {
        LoginDto dto = new LoginDto();
        dto.setUsername(username);
        dto.setPassword(password);
        return dto;
    }

    @SuppressWarnings("unchecked")
    @Test
    void loginReturnsProfileAndSetsAuthorizationHeader() {
        User user = new User().setId(1L).setUsername("markerhub")
                .setAvatar("avatar.png").setEmail("mh@qq.com")
                .setPassword(SecureUtil.md5("111111"));
        when(userService.getOne(any(Wrapper.class))).thenReturn(user);
        when(jwtUtils.generateToken(1L)).thenReturn("jwt-value");
        MockHttpServletResponse response = new MockHttpServletResponse();

        Result result = accountController.login(loginDto("markerhub", "111111"), response);

        assertEquals(200, result.getCode());
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertEquals(1L, data.get("id"));
        assertEquals("markerhub", data.get("username"));
        assertEquals("avatar.png", data.get("avatar"));
        assertEquals("mh@qq.com", data.get("email"));
        assertEquals("jwt-value", response.getHeader("Authorization"));
        assertEquals("Authorization", response.getHeader("Access-control-Expose-Headers"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void loginWithUnknownUserFails() {
        when(userService.getOne(any(Wrapper.class))).thenReturn(null);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> accountController.login(loginDto("ghost", "111111"), new MockHttpServletResponse()));
        assertEquals("用户不存在", e.getMessage());
    }

    @SuppressWarnings("unchecked")
    @Test
    void loginWithWrongPasswordFailsWithoutIssuingToken() {
        when(userService.getOne(any(Wrapper.class)))
                .thenReturn(new User().setId(1L).setPassword(SecureUtil.md5("111111")));
        MockHttpServletResponse response = new MockHttpServletResponse();

        Result result = accountController.login(loginDto("markerhub", "wrong"), response);

        assertEquals(400, result.getCode());
        assertEquals("密码不正确", result.getMsg());
        assertNull(response.getHeader("Authorization"));
    }

    @Test
    void logoutLogsOutCurrentSubject() {
        Subject subject = mock(Subject.class);
        ThreadContext.bind(subject);

        Result result = accountController.logout();

        assertEquals(200, result.getCode());
        verify(subject).logout();
    }
}
