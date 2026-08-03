package com.markerhub.util;

import cn.hutool.crypto.SecureUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void bcryptPasswordMatches() {
        String encoded = PasswordUtil.encode("111111");

        assertTrue(PasswordUtil.matches("111111", encoded));
        assertFalse(PasswordUtil.matches("111112", encoded));
        assertFalse(PasswordUtil.needsUpgrade(encoded));
    }

    @Test
    void legacyMd5PasswordMatchesAndNeedsUpgrade() {
        String legacy = SecureUtil.md5("111111");

        assertTrue(PasswordUtil.matches("111111", legacy));
        assertFalse(PasswordUtil.matches("111112", legacy));
        assertTrue(PasswordUtil.needsUpgrade(legacy));
    }

    @Test
    void blankStoredPasswordNeverMatches() {
        assertFalse(PasswordUtil.matches("111111", null));
        assertFalse(PasswordUtil.matches("111111", ""));
        assertFalse(PasswordUtil.matches(null, PasswordUtil.encode("111111")));
    }
}
