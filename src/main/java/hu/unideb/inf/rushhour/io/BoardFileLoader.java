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
 * Külső szövegfájlból vagy classpath erőforrásból játékállást beolvasó és validáló osztály.
 */
public class BoardFileLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileLoader.class);

    private final DefaultBoardFactory defaultBoardFactory;
    private final BoardValidator boardValidator;

    /**
     * A pályabetöltés eredményét, az alapértelmezett pálya használatát és az esetleges hibaokot tároló rekord.
     */
    public record LoadResult(BoardState boardState, boolean fallbackUsed, String errorMessage) {

        public LoadResult(BoardState boardState, boolean fallbackUsed) {
            this(boardState, fallbackUsed, null);
        }
    }

    public BoardFileLoader(DefaultBoardFactory defaultBoardFactory) {
        this(defaultBoardFactory, new BoardValidator());
    }

    public BoardFileLoader(DefaultBoardFactory defaultBoardFactory, BoardValidator boardValidator) {
        this.defaultBoardFactory = defaultBoardFactory;
        this.boardValidator = boardValidator;
    }

    /**
     * Betölti a pályát a classpath-ról (pl. a JAR belsejéből). Ha nem található vagy hibás, alapértelmezett pályát ad.
     */
    public LoadResult loadFromResource(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            String msg = "Érvénytelen erőforrás útvonal.";
            LOGGER.warn("{} Alapértelmezett pálya betöltése.", msg);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true, msg);
        }

        InputStream inputStream = getClass().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            String msg = "A classpath erőforrás nem található (" + resourcePath + ").";
            LOGGER.warn("{} Alapértelmezett pálya betöltése.", msg);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true, msg);
        }

        try (InputStream is = inputStream;
             Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            return loadFromReader(reader, resourcePath);
        } catch (IOException e) {
            String msg = "Hiba a classpath erőforrás olvasásakor: " + e.getMessage();
            LOGGER.warn("{} ({}) Alapértelmezett pálya használata.", msg, resourcePath);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true, msg);
        }
    }

    /**
     * Betölti a pályát a megadott fájlútvonalról. Ha nem létezik vagy hibás, az alapértelmezett pályát adja vissza.
     */
    public LoadResult loadOrDefault(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            String msg = "A megadott fájl nem található: " + filePath;
            LOGGER.warn("{} Alapértelmezett pálya betöltése.", msg);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true, msg);
        }

        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            return loadFromReader(reader, filePath.toString());
        } catch (IOException e) {
            String msg = "Hiba a pályafájl megnyitásakor: " + e.getMessage();
            LOGGER.warn("{} ({}) Alapértelmezett pálya használata.", msg, filePath);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true, msg);
        }
    }

    /**
     * Beolvassa és validálja a pálya adatait a megadott {@link Reader} adatfolyamból.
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
            Coordinate exitA;
            Coordinate exitB;
            if (exitParts.length == 2) {
                exitA = CoordinateNotation.parse(exitParts[0]);
                exitB = CoordinateNotation.parse(exitParts[1]);
            } else if (exitParts.length == 4) {
                exitA = new Coordinate(Integer.parseInt(exitParts[0]), Integer.parseInt(exitParts[1]));
                exitB = new Coordinate(Integer.parseInt(exitParts[2]), Integer.parseInt(exitParts[3]));
            } else {
                throw new IllegalArgumentException("Hibás kijárat-definíció a 2. sorban.");
            }

            boolean humanTurn = Boolean.parseBoolean(lines.get(2));

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 3; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\s+");
                char id = parts[0].charAt(0);
                Coordinate startPos;
                int length;
                Orientation orientation;

                if (parts.length == 4) {
                    startPos = CoordinateNotation.parse(parts[1]);
                    length = Integer.parseInt(parts[2]);
                    orientation = Orientation.valueOf(parts[3].toUpperCase());
                } else if (parts.length == 5) {
                    int r = Integer.parseInt(parts[1]);
                    int c = Integer.parseInt(parts[2]);
                    startPos = new Coordinate(r, c);
                    length = Integer.parseInt(parts[3]);
                    orientation = Orientation.valueOf(parts[4].toUpperCase());
                } else {
                    throw new IllegalArgumentException("Hibás járműdefiníció a(z) " + (i + 1) + ". sorban.");
                }
                vehicles.add(new Vehicle(id, startPos, length, orientation));
            }

            BoardState loadedState = new BoardState(rows, cols, vehicles, exitA, exitB, humanTurn);
            boardValidator.validate(loadedState);

            LOGGER.info("Pálya sikeresen betöltve innen: {}", sourceName);
            return new LoadResult(loadedState, false, null);
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Érvénytelen fájlformátum.";
            LOGGER.warn("Érvénytelen pályafájl ({}): {} - alapértelmezett pálya használata.", sourceName, msg);
            return new LoadResult(defaultBoardFactory.createDefaultBoard(), true, msg);
        }
    }
}