package hu.unideb.inf.rushhour.io;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játéktábla aktuális állapotát szövegfájlba mentő osztály.
 */
public class BoardFileSaver {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileSaver.class);

    /**
     * Kiírja a megadott táblaállást a célfájlba.
     */
    public void save(BoardState state, Path filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(state.rows() + " " + state.cols());
        lines.add(state.exitA().row() + " " + state.exitA().col() + " "
                + state.exitB().row() + " " + state.exitB().col());
        lines.add(String.valueOf(state.humanTurn()));

        for (Vehicle v : state.vehicles()) {
            lines.add(String.format("%c %d %d %d %s",
                    v.id(),
                    v.startPosition().row(),
                    v.startPosition().col(),
                    v.length(),
                    v.orientation().name()));
        }

        Files.write(filePath, lines);
        LOGGER.info("Játékállás sikeresen elmentve ide: {}", filePath);
    }
}