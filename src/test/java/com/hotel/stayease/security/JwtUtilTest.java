package com.hotel.stayease.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", "unit-test-secret-unit-test-secret-1234567890");
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 60_000L);
        jwtUtil.init();
    }

    @Test
    void generateAndExtract_roundTrip() {
        String token = jwtUtil.generateToken("user@x.com");
        assertNotNull(token);
        assertEquals("user@x.com", jwtUtil.extractSubject(token));
    }

    @Test
    void validateToken_true_forFreshToken() {
        String token = jwtUtil.generateToken("a@x.com");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_false_forGarbage() {
        assertFalse(jwtUtil.validateToken("not-a-jwt"));
    }

    @Test
    void extractSubject_returnsNull_forGarbage() {
        assertNull(jwtUtil.extractSubject("garbage"));
    }

    @Test
    void validateToken_false_forExpired() throws InterruptedException {
        JwtUtil shortLived = new JwtUtil();
        ReflectionTestUtils.setField(shortLived, "jwtSecret", "unit-test-secret-unit-test-secret-1234567890");
        ReflectionTestUtils.setField(shortLived, "expirationMs", 1L);
        shortLived.init();
        String token = shortLived.generateToken("x@x.com");
        Thread.sleep(50);
        assertFalse(shortLived.validateToken(token));
        assertNull(shortLived.extractSubject(token));
    }

    @Test
    void tokenSignedWithDifferentKey_invalid() {
        String token = jwtUtil.generateToken("x@x.com");
        JwtUtil other = new JwtUtil();
        ReflectionTestUtils.setField(other, "jwtSecret", "totally-different-key-totally-different-key");
        ReflectionTestUtils.setField(other, "expirationMs", 60_000L);
        other.init();
        assertFalse(other.validateToken(token));
    }
}

