package com.moc.shapes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/** A tiny connection pool for one database, so every shape pays the same connection cost. */
final class Db {
    private final BlockingQueue<Connection> idle;

    Db(String database, int size) throws SQLException {
        String host = System.getenv().getOrDefault("PG_HOST", "localhost");
        String password = System.getenv().getOrDefault("PG_PASSWORD", "moc-dev");
        String url = "jdbc:postgresql://" + host + ":5432/" + database;
        idle = new ArrayBlockingQueue<>(size);
        for (int i = 0; i < size; i++) {
            idle.add(DriverManager.getConnection(url, "moc", password));
        }
    }

    Connection take() {
        try {
            return idle.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for a connection", e);
        }
    }

    void giveBack(Connection c) {
        idle.add(c);
    }

    void execute(String sql) throws SQLException {
        Connection c = take();
        try (Statement st = c.createStatement()) {
            st.execute(sql);
        } finally {
            giveBack(c);
        }
    }

    /** Waits until the server accepts connections (the container may still be starting). */
    static Db connectWithRetry(String database, int size) throws InterruptedException {
        for (int attempt = 1; ; attempt++) {
            try {
                return new Db(database, size);
            } catch (SQLException e) {
                if (attempt >= 30) throw new IllegalStateException("database " + database + " not reachable", e);
                Thread.sleep(1000);
            }
        }
    }
}
