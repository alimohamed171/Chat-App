package com.iti.jets.server.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection is a singleton utility class that manages a HikariCP connection pool.
 * <p>
 * It provides:
 * <ul>
 *     <li>Thread-safe access to database connections via {@link #getConnection()}</li>
 *     <li>Automatic pool initialization from <code>db.properties</code></li>
 *     <li>Optional graceful shutdown of the pool via {@link #shutdown()}</li>
 * </ul>
 * </p>
 */
public class DBConnection {

    /**
     * The HikariCP DataSource (connection pool) used to serve connections.
     * Initialized once during class loading in a static block.
     */
    private static final HikariDataSource dataSource;

    static {
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {

            // Fail fast if the configuration file is missing
            if (input == null) {
                throw new RuntimeException("db.properties not found");
            }

            // Load database configuration properties
            Properties props = new Properties();
            props.load(input);

            // Configure HikariCP pool
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));

            // Pool tuning parameters
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);

            // Initialize the connection pool
            dataSource = new HikariDataSource(config);

        } catch (IOException | RuntimeException e) {
            throw new RuntimeException("Failed to init DB pool", e);
        }
    }

    /**
     * Private constructor to prevent instantiation.
     */
    private DBConnection() {}

    /**
     * Get a database connection from the HikariCP pool.
     * <p>
     * <b>Important:</b> Always close the connection after use (try-with-resources recommended),
     * which will return it to the pool instead of physically closing it.
     *
     * @return a {@link Connection} object from the pool
     * @throws SQLException if a database access error occurs or the pool is exhausted
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Shutdown the HikariCP connection pool.
     * <p>
     * This method physically closes all connections in the pool.
     * Should only be called once during server shutdown to prevent dangling connections.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
