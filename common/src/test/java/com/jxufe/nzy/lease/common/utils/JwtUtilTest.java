package com.jxufe.nzy.lease.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.Encoders;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtUtilTest {
    @Test
    void readsClaimsWithTheSameConfiguredKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String signingKey = Encoders.BASE64.encode(key);
        JwtUtil issuer = new JwtUtil(signingKey);
        JwtUtil verifier = new JwtUtil(signingKey);

        Claims claims = verifier.parseToken(issuer.createToken(8L, "test-user")).getPayload();

        assertEquals(8L, claims.get("id", Long.class));
        assertEquals("test-user", claims.get("username", String.class));
    }
}
