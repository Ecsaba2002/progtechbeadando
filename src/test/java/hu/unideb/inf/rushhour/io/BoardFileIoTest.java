package hu.unideb.inf.rushhour.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import hu.unideb.inf.rushhour.io.BoardFileLoader;
import hu.unideb.inf.rushhour.io.BoardFileSaver;
import hu.unideb.inf.rushhour.io.DefaultBoardFactory;
import hu.unideb.inf.rushhour.model.BoardState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoardFileIoTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadRoundTrip() throws IOException {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardState original = factory.createDefaultBoard();

        BoardFileSaver saver = new BoardFileSaver();
        BoardFileLoader loader = new BoardFileLoader(factory);

        Path file = tempDir.resolve("saved_board.txt");
        saver.save(original, file);

        BoardState loaded = loader.loadOrDefault(file);
        assertEquals(original.rows(), loaded.rows());
        assertEquals(original.cols(), loaded.cols());
        assertEquals(original.vehicles().size(), loaded.vehicles().size());
        assertEquals(original.exitA(), loaded.exitA());
    }

    @Test
    void testLoadMissingFileReturnsDefault() {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        BoardState loaded = loader.loadOrDefault(tempDir.resolve("non_existent.txt"));
        assertNotNull(loaded);
        assertEquals(6, loaded.rows());
        assertEquals(12, loaded.cols());
    }

    @Test
    void testLoadCorruptedFileReturnsDefault() throws IOException {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        Path badFile = tempDir.resolve("corrupted.txt");
        Files.writeString(badFile, "hibas tartalom");

        BoardState loaded = loader.loadOrDefault(badFile);
        assertEquals(6, loaded.rows());
    }
}