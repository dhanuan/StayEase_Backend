package com.hotel.stayease.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenBlacklistTest {

    @Test
    void blacklist_addsToken_andIsBlacklistedReturnsTrue() {
        TokenBlacklist bl = new TokenBlacklist();
        bl.blacklist("abc");
        assertTrue(bl.isBlacklisted("abc"));
    }

    @Test
    void isBlacklisted_returnsFalse_forUnknown() {
        TokenBlacklist bl = new TokenBlacklist();
        assertFalse(bl.isBlacklisted("nope"));
    }

    @Test
    void blacklist_null_isNoOp() {
        TokenBlacklist bl = new TokenBlacklist();
        bl.blacklist(null);
        assertFalse(bl.isBlacklisted(null));
    }

    @Test
    void blacklist_blank_isNoOp() {
        TokenBlacklist bl = new TokenBlacklist();
        bl.blacklist("   ");
        assertFalse(bl.isBlacklisted("   "));
    }

    @Test
    void blacklist_multipleTokens() {
        TokenBlacklist bl = new TokenBlacklist();
        bl.blacklist("a");
        bl.blacklist("b");
        assertTrue(bl.isBlacklisted("a"));
        assertTrue(bl.isBlacklisted("b"));
        assertFalse(bl.isBlacklisted("c"));
    }
}

