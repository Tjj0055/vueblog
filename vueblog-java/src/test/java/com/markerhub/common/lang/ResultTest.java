package com.markerhub.common.lang;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResultTest {

    @Test
    void succWithDataUsesDefaultCodeAndMsg() {
        Result result = Result.succ("data");

        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMsg());
        assertEquals("data", result.getData());
    }

    @Test
    void succWithExplicitCodeAndMsg() {
        Result result = Result.succ(201, "created", 1L);

        assertEquals(201, result.getCode());
        assertEquals("created", result.getMsg());
        assertEquals(1L, result.getData());
    }

    @Test
    void failWithMsgOnlyUsesCode400AndNullData() {
        Result result = Result.fail("出错了");

        assertEquals(400, result.getCode());
        assertEquals("出错了", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void failWithMsgAndData() {
        Result result = Result.fail("出错了", "detail");

        assertEquals(400, result.getCode());
        assertEquals("detail", result.getData());
    }

    @Test
    void failWithExplicitCode() {
        Result result = Result.fail(401, "未登录", null);

        assertEquals(401, result.getCode());
        assertEquals("未登录", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void equalityIsValueBased() {
        assertEquals(Result.succ("a"), Result.succ("a"));
        assertEquals(Result.succ("a").hashCode(), Result.succ("a").hashCode());
    }
}
