package com.quizapp.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBConnection {

    private static volatile Map<String, String> cachedDotEnv;
    private static volatile HikariDataSource dataSource;
    private static final Object POOL_LOCK = new Object();

    private static String resolveSetting(String key) {
        String value = System.getenv(key);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        value = System.getProperty(key);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        Map<String, String> envFile = loadDotEnv();
        value = envFile.get(key);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return null;
    }

    private static Map<String, String> loadDotEnv() {
        if (cachedDotEnv != null) {
            return cachedDotEnv;
        }
        Map<String, String> values = new HashMap<>();
        String catalinaBase = System.getProperty("catalina.base");
        Path[] candidates = new Path[]{
                Paths.get(".env"),
                Paths.get("..", ".env"),
                catalinaBase != null ? Paths.get(catalinaBase, "conf", ".env") : null
        };
        for (Path candidate : candidates) {
            if (candidate == null || !Files.isRegularFile(candidate)) {
                continue;
            }
            try {
                List<String> lines = Files.readAllLines(candidate, StandardCharsets.UTF_8);
                for (String rawLine : lines) {
                    String line = rawLine.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    int eq = line.indexOf('=');
                    if (eq <= 0) {
                        continue;
                    }
                    String k = line.substring(0, eq).trim();
                    String v = line.substring(eq + 1).trim();
                    if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
                        v = v.substring(1, v.length() - 1);
                    }
                    values.putIfAbsent(k, v);
                }
                break;
            } catch (IOException ignored) {
                // Ignore unreadable candidate and continue fallback search.
            }
        }
        cachedDotEnv = values;
        return values;
    }

    private static HikariDataSource getOrCreatePool() throws SQLException {
        HikariDataSource current = dataSource;
        if (current != null && !current.isClosed()) {
            return current;
        }
        synchronized (POOL_LOCK) {
            current = dataSource;
            if (current != null && !current.isClosed()) {
                return current;
            }

            String url = resolveSetting("DB_URL");
            String user = resolveSetting("DB_USERNAME");
            String password = resolveSetting("DB_PASSWORD");

            if (url == null || url.isBlank()
                    || user == null || user.isBlank()
                    || password == null || password.isBlank()) {
                throw new SQLException(
                        "Database environment variables (DB_URL, DB_USERNAME, DB_PASSWORD) are missing!"
                );
            }

            if (url.startsWith("postgresql://")) {
                url = "jdbc:" + url;
            }

            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("PostgreSQL JDBC Driver not found!", e);
            }

            HikariConfig config = new HikariConfig();
            config.setDriverClassName("org.postgresql.Driver");
            config.setJdbcUrl(url);
            config.setUsername(user);
            config.setPassword(password);
            config.setPoolName("StudyTrackNeonPool");
            config.setMaximumPoolSize(5);
            config.setMinimumIdle(1);
            config.setConnectionTimeout(15_000);
            config.setIdleTimeout(180_000);
            config.setMaxLifetime(300_000);
            config.setKeepaliveTime(90_000);
            config.setConnectionTestQuery("SELECT 1");

            dataSource = new HikariDataSource(config);
            return dataSource;
        }
    }

    public static Connection getConnection() throws SQLException {
        return getOrCreatePool().getConnection();
    }

    public static void closePool() {
        synchronized (POOL_LOCK) {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
                dataSource = null;
            }
        }
    }
}
