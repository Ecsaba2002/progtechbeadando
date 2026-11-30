package hu.unideb.inf.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Direction;
import hu.unideb.inf.rushhour.model.Move;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameEngineTest {

    private GameEngine engine;
    private BoardState sampleBoard;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Coordinate(3, 4), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Coordinate(1, 3), 3, Orientation.VERTICAL)
        );
        sampleBoard = new BoardState(6, 6, vehicles, new Coordinate(2, 5), new Coordinate(3, 0), true);
    }

    @Test
    void testValidHorizontalMove() {
        Move move = new Move('A', Direction.LEFT, 1);
        assertTrue(engine.isValidMove(sampleBoard, move));

        BoardState next = engine.applyMove(sampleBoard, move);
        assertEquals(new Coordinate(2, 0), next.findVehicleById('A').orElseThrow().startPosition());
        assertFalse(next.humanTurn());
    }

    @Test
    void testInvalidMoveWrongOrientation() {
        assertFalse(engine.isValidMove(sampleBoard, new Move('A', Direction.UP, 1)));
        assertFalse(engine.isValidMove(sampleBoard, new Move('C', Direction.LEFT, 1)));
    }

    @Test
    void testInvalidMoveCollisionAndNoJumping() {
        // C a (1,3), (2,3), (3,3) mezőkön áll, így A nem léphet rá és nem ugorhatja át
        assertFalse(engine.isValidMove(sampleBoard, new Move('A', Direction.RIGHT, 1)));
        assertFalse(engine.isValidMove(sampleBoard, new Move('A', Direction.RIGHT, 2)));
    }

    @Test
    void testInvalidMoveOutOfBounds() {
        assertFalse(engine.isValidMove(sampleBoard, new Move('A', Direction.LEFT, 2)));
        assertFalse(engine.isValidMove(sampleBoard, new Move('C', Direction.UP, 2)));
        assertFalse(engine.isValidMove(sampleBoard, new Move('Z', Direction.LEFT, 1)));
        assertFalse(engine.isValidMove(null, null));
    }

    @Test
    void testApplyInvalidMoveThrowsException() {
        Move invalid = new Move('A', Direction.DOWN, 1);
        assertThrows(IllegalArgumentException.class, () -> engine.applyMove(sampleBoard, invalid));
    }

    @Test
    void testHumanWinCondition() {
        BoardState almostWon = new BoardState(
                6, 6,
                List.of(new Vehicle('A', new Coordinate(2, 4), 2, Orientation.HORIZONTAL)),
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                true
        );
        assertEquals(Winner.NONE, engine.checkWinner(almostWon));

        Move winningMove = new Move('A', Direction.RIGHT, 1);
        assertTrue(engine.isValidMove(almostWon, winningMove));
        BoardState wonState = engine.applyMove(almostWon, winningMove);
        assertEquals(Winner.HUMAN, engine.checkWinner(wonState));
    }

    @Test
    void testAiWinCondition() {
        BoardState aiAlmostWon = new BoardState(
                6, 6,
                List.of(new Vehicle('B', new Coordinate(3, 0), 2, Orientation.HORIZONTAL)),
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                false
        );
        Move winningMove = new Move('B', Direction.LEFT, 1);
        assertTrue(engine.isValidMove(aiAlmostWon, winningMove));
        BoardState wonState = engine.applyMove(aiAlmostWon, winningMove);
        assertEquals(Winner.AI, engine.checkWinner(wonState));
    }

    @Test
    void testGetValidMovesForVehicle() {
        Vehicle carA = sampleBoard.findVehicleById('A').orElseThrow();
        List<Move> moves = engine.getValidMovesForVehicle(sampleBoard, carA);
        assertEquals(1, moves.size());
        assertEquals(new Move('A', Direction.LEFT, 1), moves.getFirst());
    }
}