package hu.unideb.inf.rushhour.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játékosok győzelmeit H2 adatbázisban tároló és lekérdező osztály.
 */
public class ScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScoreRepository.class);

    private final String jdbcUrl;

    public ScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initDatabase();
    }

    private void initDatabase() {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS high_scores (
                    player_name VARCHAR(100) PRIMARY KEY,
                    wins INT NOT NULL
                )
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            LOGGER.error("Hiba az adatbázis inicializálásakor: {}", e.getMessage());
            throw new RuntimeException("Nem sikerült inicializálni az adatbázist.", e);
        }
    }

    /**
     * Növeli az adott játékos győzelmeinek számát 1-gyel (vagy beszúrja, ha még nem szerepel).
     */
    public void recordWin(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return;
        }
        String normalizedName = playerName.trim();
        String updateSql = "UPDATE high_scores SET wins = wins + 1 WHERE player_name = ?";
        String insertSql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";

        try (Connection conn = DriverManager.getConnection(jdbcUrl)) {
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, normalizedName);
                int updatedRows = updateStmt.executeUpdate();
                if (updatedRows == 0) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, normalizedName);
                        insertStmt.executeUpdate();
                    }
                }
            }
            LOGGER.info("Győzelem rögzítve: {}", normalizedName);
        } catch (SQLException e) {
            LOGGER.error("Hiba a győzelem mentésekor: {}", e.getMessage());
        }
    }

    /**
     * Visszaadja a ranglistát a győzelmek száma szerint csökkenő sorrendben.
     */
    public List<PlayerScore> getTopScores() {
        String querySql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        List<PlayerScore> scores = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(querySql)) {

            while (rs.next()) {
                scores.add(new PlayerScore(
                        rs.getString("player_name"),
                        rs.getInt("wins")
                ));
            }
        } catch (SQLException e) {
            LOGGER.error("Hiba a high score lista lekérdezésekor: {}", e.getMessage());
        }
        return scores;
    }
}