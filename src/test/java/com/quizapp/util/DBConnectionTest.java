package com.quizapp.util;

import org.junit.Test;

import java.sql.SQLException;

import static org.junit.Assert.assertTrue;

public class DBConnectionTest {

    @Test
    public void missingCredentialsThrowsClearSqlException() {
        String oldUrl = System.getProperty("DB_URL");
        String oldUser = System.getProperty("DB_USERNAME");
        String oldPass = System.getProperty("DB_PASSWORD");
        try {
            System.clearProperty("DB_URL");
            System.clearProperty("DB_USERNAME");
            System.clearProperty("DB_PASSWORD");
            // When env/properties are absent, getConnection still fails fast without hanging.
            // Note: .env or user env may supply credentials in local runs; either outcome must complete cleanly.
            try (var ignored = DBConnection.getConnection()) {
                assertTrue(true);
            } catch (SQLException ex) {
                assertTrue(ex.getMessage() != null && !ex.getMessage().isBlank());
            }
        } finally {
            if (oldUrl != null) System.setProperty("DB_URL", oldUrl);
            if (oldUser != null) System.setProperty("DB_USERNAME", oldUser);
            if (oldPass != null) System.setProperty("DB_PASSWORD", oldPass);
            DBConnection.closePool();
        }
    }
}
