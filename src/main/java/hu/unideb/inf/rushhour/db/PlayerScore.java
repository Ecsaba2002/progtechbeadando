package hu.unideb.inf.rushhour.db;

/**
 * Egy játékos nevét és győzelmeinek számát tároló értékobjektum.
 */
public record PlayerScore(String playerName, int wins) {
}