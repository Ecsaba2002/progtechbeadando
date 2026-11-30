package hu.unideb.inf.rushhour.db;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ScoreRepositoryTest {

    @Test
    void testRecordAndRetrieveWins() {
        String inMemoryUrl = "jdbc:h2:mem:testdb_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        ScoreRepository repo = new ScoreRepository(inMemoryUrl);

        repo.recordWin("Anna");
        repo.recordWin("Bela");
        repo.recordWin("Anna");

        List<PlayerScore> top = repo.getTopScores();
        assertEquals(2, top.size());
        assertEquals("Anna", top.get(0).playerName());
        assertEquals(2, top.get(0).wins());
        assertEquals("Bela", top.get(1).playerName());
        assertEquals(1, top.get(1).wins());
    }
}