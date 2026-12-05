package com.quizapp.util;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class DBConnection {

    private static final int MAX_IDLE_CONNECTIONS = 10;
    private static final int MAX_ACTIVE_CONNECTIONS = resolveIntSetting("DB_MAX_POOL_SIZE", 25);
    private static final long ACQUIRE_TIMEOUT_SECONDS = 15;
    private static final long MAX_LIFETIME_MS = 240_000L;
    private static final long VALIDATION_SKIP_WINDOW_MS = 15_000L;

    private static final ArrayBlockingQueue<PooledSlot> IDLE_POOL = new ArrayBlockingQueue<>(MAX_IDLE_CONNECTIONS);
    private static final Semaphore CONNECTION_PERMITS = new Semaphore(MAX_ACTIVE_CONNECTIONS, true);
    private static volatile Map<String, String> cachedDotEnv;

    private static int resolveIntSetting(String key, int defaultValue) {
        String raw = resolveSetting(key);
        if (raw == null) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(raw);
            return parsed > 0 ? parsed : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static final class PooledSlot {
        final Connection connection;
        final long createdAtMs;
        volatile long lastUsedAtMs;

        PooledSlot(Connection connection, long createdAtMs) {
            this.connection = connection;
            this.createdAtMs = createdAtMs;
            this.lastUsedAtMs = createdAtMs;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - createdAtMs > MAX_LIFETIME_MS;
        }

        boolean needsValidation() {
            return System.currentTimeMillis() - lastUsedAtMs > VALIDATION_SKIP_WINDOW_MS;
        }
    }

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

    private static PooledSlot openPhysicalConnection() throws SQLException {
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

        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", password);
        props.setProperty("connectTimeout", "10");
        props.setProperty("socketTimeout", "30");

        Connection raw = DriverManager.getConnection(url, props);
        return new PooledSlot(raw, System.currentTimeMillis());
    }

    private static Connection wrapPooledConnection(PooledSlot slot) {
        AtomicBoolean closed = new AtomicBoolean(false);
        return (Connection) Proxy.newProxyInstance(
                DBConnection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("close".equals(name) && (args == null || args.length == 0)) {
                        if (closed.compareAndSet(false, true)) {
                            try {
                                releaseSlot(slot);
                            } finally {
                                CONNECTION_PERMITS.release();
                            }
                        }
                        return null;
                    }
                    if ("isClosed".equals(name) && (args == null || args.length == 0)) {
                        return closed.get() || slot.connection.isClosed();
                    }
                    if (closed.get()) {
                        throw new SQLException("Connection has already been closed.");
                    }
                    try {
                        return method.invoke(slot.connection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    private static void releaseSlot(PooledSlot slot) {
        try {
            if (!slot.isExpired() && !slot.connection.isClosed()) {
                if (!slot.connection.getAutoCommit()) {
                    slot.connection.rollback();
                    slot.connection.setAutoCommit(true);
                }
                slot.lastUsedAtMs = System.currentTimeMillis();
                if (IDLE_POOL.offer(slot)) {
                    return;
                }
            }
        } catch (SQLException ignored) {
            // Fall through and physically close broken connection.
        }
        closeQuietly(slot.connection);
    }

    public static Connection getConnection() throws SQLException {
        boolean acquired;
        try {
            acquired = CONNECTION_PERMITS.tryAcquire(ACQUIRE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while waiting for a database connection.", e);
        }
        if (!acquired) {
            throw new SQLException("Database connection pool is busy. Please try again.");
        }

        try {
            PooledSlot slot;
            while ((slot = IDLE_POOL.poll()) != null) {
                try {
                    if (!slot.isExpired()
                            && !slot.connection.isClosed()
                            && (!slot.needsValidation() || slot.connection.isValid(2))) {
                        slot.lastUsedAtMs = System.currentTimeMillis();
                        return wrapPooledConnection(slot);
                    }
                } catch (SQLException ignored) {
                    // Discard stale connection and try next.
                }
                closeQuietly(slot.connection);
            }
            return wrapPooledConnection(openPhysicalConnection());
        } catch (SQLException | RuntimeException e) {
            CONNECTION_PERMITS.release();
            throw e;
        }
    }

    public static void closePool() {
        PooledSlot slot;
        while ((slot = IDLE_POOL.poll()) != null) {
            closeQuietly(slot.connection);
        }
    }

    private static void closeQuietly(Connection c) {
        try {
            if (c != null && !c.isClosed()) {
                c.close();
            }
        } catch (SQLException ignored) {
            // Ignore cleanup exception.
        }
    }
}
