package task.common;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import task.service.InputRules;

class DesignBoundaryTest {
    @Test
    void storesSaltedPasswordInExactly32Characters() throws Exception {
        var hasher = new PasswordHasher();
        char[] password = "確認用のパスワード".toCharArray();
        String first = hasher.hash(password);
        String second = hasher.hash(password);
        assertEquals(32, first.length());
        assertNotEquals(first, second);
        assertTrue(hasher.matches(password, first));
        assertFalse(hasher.matches("不一致".toCharArray(), first));
    }

    @Test
    void appliesTokyoDateBoundary() {
        assertEquals(LocalDate.of(2026, 11, 29), BusinessDates.today(
                Clock.fixed(Instant.parse("2026-11-28T15:00:00Z"), ZoneOffset.UTC)));
        assertEquals(LocalDate.of(2026, 11, 28), BusinessDates.today(
                Clock.fixed(Instant.parse("2026-11-28T14:59:59Z"), ZoneOffset.UTC)));
    }

    @Test
    void validatesJapaneseAndSupplementaryCharactersByCodePoint() {
        var errors = new HashMap<String, String>();
        InputRules.length(errors, "taskName", "😀".repeat(50), 50, true);
        assertTrue(errors.isEmpty());
        InputRules.length(errors, "taskName", "😀".repeat(51), 50, true);
        assertEquals("E002", errors.get("taskName"));
        InputRules.length(errors, "comment", "　", 100, true);
        assertEquals("E001", errors.get("comment"));
    }
}
