package com.markerhub.common.exception;

import com.markerhub.common.lang.Result;
import com.markerhub.entity.User;
import org.apache.shiro.ShiroException;
import org.apache.shiro.authz.UnauthenticatedException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shiroExceptionMapsTo401() {
        ShiroException e = new UnauthenticatedException("未登录");

        Result result = handler.handler(e);

        assertEquals(401, result.getCode());
        assertEquals("未登录", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void illegalArgumentExceptionMapsTo400() {
        Result result = handler.handler(new IllegalArgumentException("该博客已被删除"));

        assertEquals(400, result.getCode());
        assertEquals("该博客已被删除", result.getMsg());
    }

    @Test
    void runtimeExceptionMapsTo400() {
        Result result = handler.handler(new RuntimeException("boom"));

        assertEquals(400, result.getCode());
        assertEquals("boom", result.getMsg());
    }

    @Test
    void validationExceptionReturnsFirstFieldMessage() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new User(), "user");
        bindingResult.rejectValue("username", "NotBlank", "昵称不能为空");
        Method method = Sample.class.getDeclaredMethod("save", User.class);
        MethodArgumentNotValidException e =
                new MethodArgumentNotValidException(new MethodParameter(method, 0), bindingResult);

        Result result = handler.handler(e);

        assertEquals(400, result.getCode());
        assertEquals("昵称不能为空", result.getMsg());
    }

    private static class Sample {
        @SuppressWarnings("unused")
        void save(User user) {
        }
    }
}
