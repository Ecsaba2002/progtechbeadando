package hu.unideb.inf.rushhour.io;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Külső szövegfájlból játékállást beolvasó osztály.
 */
public class BoardFileLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileLoader.class);

    private final DefaultBoardFactory defaultBoardFactory;

    public BoardFileLoader(DefaultBoardFactory defaultBoardFactory) {
        this.defaultBoardFactory = defaultBoardFactory;
    }

    /**
     * Betölti a pályát a megadott útvonalról. Ha nem létezik vagy hibás, az alapértelmezett pályát adja vissza.
     */
    public BoardState loadOrDefault(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            LOGGER.warn("A bemeneti fájl nem található ({}), alapértelmezett pálya betöltése.", filePath);
            return defaultBoardFactory.createDefaultBoard();
        }

        try {
            List<String> lines = Files.readAllLines(filePath).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .toList();

            if (lines.size() < 3) {
                throw new IllegalArgumentException("Túl kevés sor a pályafájlban.");
            }

            String[] sizeParts = lines.get(0).split("\\s+");
            int rows = Integer.parseInt(sizeParts[0]);
            int cols = Integer.parseInt(sizeParts[1]);

            String[] exitParts = lines.get(1).split("\\s+");
            Coordinate exitA = new Coordinate(Integer.parseInt(exitParts[0]), Integer.parseInt(exitParts[1]));
            Coordinate exitB = new Coordinate(Integer.parseInt(exitParts[2]), Integer.parseInt(exitParts[3]));

            boolean humanTurn = Boolean.parseBoolean(lines.get(2));

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 3; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\s+");
                char id = parts[0].charAt(0);
                int r = Integer.parseInt(parts[1]);
                int c = Integer.parseInt(parts[2]);
                int length = Integer.parseInt(parts[3]);
                Orientation orientation = Orientation.valueOf(parts[4].toUpperCase());
                vehicles.add(new Vehicle(id, new Coordinate(r, c), length, orientation));
            }

            LOGGER.info("Pálya sikeresen betöltve innen: {}", filePath);
            return new BoardState(rows, cols, vehicles, exitA, exitB, humanTurn);
        } catch (Exception e) {
            LOGGER.warn("Hiba a pályafájl beolvasásakor ({}), alapértelmezett pálya használata: {}",
                    filePath, e.getMessage());
            return defaultBoardFactory.createDefaultBoard();
        }
    }
}