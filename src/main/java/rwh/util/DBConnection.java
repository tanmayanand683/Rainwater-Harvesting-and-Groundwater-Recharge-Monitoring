package rwh.util;

import rwh.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens MySQL JDBC connections and creates tables/views on first launch. */
public final class DBConnection {
    private static final String URL = env("RWH_DB_URL", "jdbc:mysql://localhost:3306/rwh_db");
    private static final String USER = env("RWH_DB_USER", "root");
    private static final String PASSWORD = env("RWH_DB_PASSWORD", "");

    private DBConnection() { }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** A unit of work that may throw a checked business exception. */
    @FunctionalInterface
    public interface TransactionWork<T, E extends Exception> {
        T run(Connection connection) throws E;
    }

    /** All DAO operations in the callback must use the supplied connection. */
    public static <T, E extends Exception> T transaction(TransactionWork<T, E> work) throws E {
        try (Connection c = get()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (Exception | Error failure) {
                try { c.rollback(); }
                catch (SQLException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
                throw failure;
            }
        } catch (SQLException e) {
            throw new DataAccessException("MySQL transaction failed: " + e.getMessage(), e);
        }
    }

    /** The database itself must already exist; its tables and view are created here. */
    public static void init() {
        try (InputStream input = DBConnection.class.getResourceAsStream("/schema.sql")) {
            if (input == null) throw new IOException("schema.sql resource missing");
            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection c = get(); Statement s = c.createStatement()) {
                // This resource contains simple SQL statements, without embedded semicolons.
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) s.execute(sql);
                }
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Could not initialise MySQL. Check that MySQL is running, " +
                    "the database exists and RWH_DB_USER / RWH_DB_PASSWORD are correct.\n" + e.getMessage(), e);
        }
    }
}
