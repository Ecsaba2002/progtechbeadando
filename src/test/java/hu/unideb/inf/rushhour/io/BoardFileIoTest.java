package hu.unideb.inf.rushhour.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

        BoardFileLoader.LoadResult result = loader.loadOrDefault(file);
        assertFalse(result.fallbackUsed());

        BoardState loaded = result.boardState();
        assertEquals(original.rows(), loaded.rows());
        assertEquals(original.cols(), loaded.cols());
        assertEquals(original.vehicles().size(), loaded.vehicles().size());
        assertEquals(original.exitA(), loaded.exitA());
    }

    @Test
    void testLoadMissingFileReturnsDefault() {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        BoardFileLoader.LoadResult result = loader.loadOrDefault(tempDir.resolve("non_existent.txt"));
        assertTrue(result.fallbackUsed());
        assertNotNull(result.boardState());
        assertEquals(6, result.boardState().rows());
        assertEquals(12, result.boardState().cols());
    }

    @Test
    void testLoadCorruptedFileReturnsDefault() throws IOException {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        Path badFile = tempDir.resolve("corrupted.txt");
        Files.writeString(badFile, "hibas tartalom");

        BoardFileLoader.LoadResult result = loader.loadOrDefault(badFile);
        assertTrue(result.fallbackUsed());
        assertEquals(6, result.boardState().rows());
    }

    @Test
    void testLoadFromResourceLoadsShippedBoard() {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        BoardFileLoader.LoadResult result = loader.loadFromResource("/board.txt");
        assertFalse(result.fallbackUsed());
        assertNotNull(result.boardState());
    }

    @Test
    void testLoadMissingResourceReturnsFallback() {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        BoardFileLoader.LoadResult result = loader.loadFromResource("/missing_board.txt");
        assertTrue(result.fallbackUsed());
        assertNotNull(result.boardState());
    }

    @Test
    void givenMapWithOverlappingCars_whenLoadOrDefault_thenRejectsWithClearMessage() throws IOException {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        BoardFileLoader loader = new BoardFileLoader(factory);

        Path invalidMap = tempDir.resolve("overlapping.txt");
        Files.writeString(invalidMap, """
                6 12
                l3 a4
                true
                A b3 2 HORIZONTAL
                B j4 2 HORIZONTAL
                C c2 3 VERTICAL
                """);

        BoardFileLoader.LoadResult result = loader.loadOrDefault(invalidMap);
        assertTrue(result.fallbackUsed());
        assertNotNull(result.errorMessage());
        assertTrue(result.errorMessage().contains("átfedése"));
    }
}