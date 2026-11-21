package com.lifegrid.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private final String validSecret = "LifeGridSecretKeyForTestingAndValidation2026SecureKey!";

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        jwtTokenProvider.setJwtSecret(validSecret);
        jwtTokenProvider.setJwtExpirationMs(86400000L);
    }

    @Test
    void testValidateSecret_WithValidSecret_Succeeds() {
        assertDoesNotThrow(() -> jwtTokenProvider.validateSecret());
    }

    @Test
    void testValidateSecret_WithNullSecret_ThrowsException() {
        jwtTokenProvider.setJwtSecret(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jwtTokenProvider.validateSecret());
        assertTrue(ex.getMessage().contains("JWT_SECRET is missing or empty"));
    }

    @Test
    void testValidateSecret_WithEmptySecret_ThrowsException() {
        jwtTokenProvider.setJwtSecret("   ");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jwtTokenProvider.validateSecret());
        assertTrue(ex.getMessage().contains("JWT_SECRET is missing or empty"));
    }

    @Test
    void testValidateSecret_WithShortSecret_ThrowsException() {
        jwtTokenProvider.setJwtSecret("too-short-secret");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jwtTokenProvider.validateSecret());
        assertTrue(ex.getMessage().contains("insufficiently strong"));
    }

    @Test
    void testGenerateAndValidateToken_PreservesAlgorithmAndBehavior() {
        jwtTokenProvider.validateSecret();
        String username = "testuser";
        String token = jwtTokenProvider.generateToken(username);

        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3);
        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals(username, jwtTokenProvider.getUsernameFromToken(token));
    }

    @Test
    void testValidateToken_WithInvalidToken_ReturnsFalse() {
        jwtTokenProvider.validateSecret();
        assertFalse(jwtTokenProvider.validateToken("invalid.token.structure"));
    }
}
