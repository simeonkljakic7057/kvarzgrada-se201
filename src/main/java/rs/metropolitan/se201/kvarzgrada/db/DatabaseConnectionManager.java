package rs.metropolitan.se201.kvarzgrada.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton menadžer konekcije sa bazom podataka (P4-EO2, P4-EO5).
 */
public final class DatabaseConnectionManager {
    private static volatile DatabaseConnectionManager instance;
    private String jdbcUrl;
    private String username;
    private String password;

    private DatabaseConnectionManager(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionManager(
                            "jdbc:h2:mem:kvarzgrada;DB_CLOSE_DELAY=-1", "sa", "");
                }
            }
        }
        return instance;
    }

    public static synchronized void configure(String jdbcUrl, String username, String password) {
        instance = new DatabaseConnectionManager(jdbcUrl, username, password);
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    public void initializeSchema(Path schemaFile) throws SQLException, IOException {
        String rawSql = Files.readString(schemaFile, StandardCharsets.UTF_8);
        String cleanedSql = rawSql.replaceAll("(?m)^--.*$", "");
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String command : cleanedSql.split(";")) {
                String trimmed = command.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    public void resetDatabase(Path schemaFile) throws SQLException, IOException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("DROP ALL OBJECTS");
        }
        initializeSchema(schemaFile);
    }
}
