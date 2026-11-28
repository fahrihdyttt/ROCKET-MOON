package com.game.db;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ScoreRepositoryTest {

    @Test
    public void sanitizeTrimsAndKeepsAllowedCharacters() {
        assertEquals("Budi_01", ScoreRepository.sanitizeUsername("  Budi_01  "));
    }

    @Test
    public void sanitizeRemovesUnsafeCharacters() {
        assertEquals("Budi DROP TABLE", ScoreRepository.sanitizeUsername("Budi'; DROP TABLE"));
    }

    @Test
    public void sanitizeLimitsLength() {
        String result = ScoreRepository.sanitizeUsername("abcdefghijklmnopqrstuvwxyz");
        assertEquals(ScoreRepository.MAX_USERNAME_LENGTH, result.length());
    }

    @Test
    public void sanitizeHandlesNullAndBlank() {
        assertEquals("", ScoreRepository.sanitizeUsername(null));
        assertEquals("", ScoreRepository.sanitizeUsername("   "));
    }
}
