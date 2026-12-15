package hu.unideb.inf.rushhour.io;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Külső szövegfájlból vagy classpath erőforrásból játékállást beolvasó osztály.
 */
public class BoardFileLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileLoader.class);

    private final DefaultBoardFactory defaultBoardFactory;

    /**
     * A pályabetöltés eredményét és az alapértelmezett pálya használatát jelző rekord.
     */
    public record LoadResult(BoardState boardState, boolean fallbackUsed) {
    }

    public BoardFileLoader(DefaultBoardFactory defaultBoardFactory) {
        this.defaultBoardFactory = defaultBoardFactory;
    }

    /**
     * Betölti a pályát a classpath-ról (pl. a JAR belsejéből). Ha nem található vagy hibás, alapértelmezett pályát ad.
     */
    public LoadResult loadFromResource(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            LOGGER.warn("Érvénytelen erőforrás útvonal, alapértelmezett pálya betöltése.");
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true);
        }

        InputStream inputStream = getClass().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            LOGGER.warn("A classpath erőforrás nem található ({}), alapértelmezett pálya betöltése.", resourcePath);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true);
        }

        try (InputStream is = inputStream;
             Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            return loadFromReader(reader, resourcePath);
        } catch (IOException e) {
            LOGGER.warn("Hiba a classpath erőforrás olvasásakor ({}), alapértelmezett pálya használata: {}",
                    resourcePath, e.getMessage());
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true);
        }
    }

    /**
     * Betölti a pályát a megadott fájlútvonalról. Ha nem létezik vagy hibás, az alapértelmezett pályát adja vissza.
     */
    public LoadResult loadOrDefault(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            LOGGER.warn("A bemeneti fájl nem található ({}), alapértelmezett pálya betöltése.", filePath);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true);
        }

        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            return loadFromReader(reader, filePath.toString());
        } catch (IOException e) {
            LOGGER.warn("Hiba a pályafájl megnyitásakor ({}), alapértelmezett pálya használata: {}",
                    filePath, e.getMessage());
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true);
        }
    }

    /**
     * Beolvassa a pálya adatait a megadott {@link Reader} adatfolyamból.
     */
    public LoadResult loadFromReader(Reader reader, String sourceName) {
        try {
            List<String> lines = new BufferedReader(reader).lines()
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

            LOGGER.info("Pálya sikeresen betöltve innen: {}", sourceName);
            return new LoadResult(new BoardState(rows, cols, vehicles, exitA, exitB, humanTurn), false);
        } catch (Exception e) {
            LOGGER.warn("Hiba a pályafájl beolvasásakor ({}), alapértelmezett pálya használata: {}",
                    sourceName, e.getMessage());
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true);
        }
    }
}