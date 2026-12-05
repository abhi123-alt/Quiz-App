package com.quizapp.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class PasswordUtilTest {

    @Test
    public void hashesAndVerifiesPasswordsWithBcrypt() {
        String raw = "StrongPass@2026";
        String hashed = PasswordUtil.hash(raw);

        assertTrue(PasswordUtil.isBcryptHash(hashed));
        assertNotEquals(raw, hashed);
        assertTrue(PasswordUtil.verify(raw, hashed));
        assertFalse(PasswordUtil.verify("WrongPass", hashed));
    }

    @Test
    public void supportsLegacyPlaintextVerificationForUpgrade() {
        assertFalse(PasswordUtil.isBcryptHash("LegacyPlain123"));
        assertTrue(PasswordUtil.verify("LegacyPlain123", "LegacyPlain123"));
        assertFalse(PasswordUtil.verify("Other", "LegacyPlain123"));
    }

    @Test
    public void generatesDistinctTokensAndFixedSha256Hex() {
        String t1 = PasswordUtil.generateSecureToken();
        String t2 = PasswordUtil.generateSecureToken();
        assertNotEquals(t1, t2);
        assertEquals(64, PasswordUtil.sha256Hex(t1).length());
        assertEquals(PasswordUtil.sha256Hex(t1), PasswordUtil.sha256Hex(t1));
    }
}
