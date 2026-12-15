package hu.unideb.inf.rushhour.io;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.Test;

class BoardValidatorTest {

    private final BoardValidator validator = new BoardValidator();

    @Test
    void givenValidDefaultBoard_whenValidate_thenSucceeds() {
        BoardState board = new DefaultBoardFactory().createDefaultBoard();

        assertDoesNotThrow(() -> validator.validate(board));
    }

    @Test
    void givenOverlappingVehicles_whenValidate_thenThrowsWithClearMessage() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Coordinate(3, 8), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Coordinate(1, 2), 3, Orientation.VERTICAL)
        );
        BoardState board = new BoardState(6, 12, vehicles, new Coordinate(2, 11), new Coordinate(3, 0), true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
        assertTrue(ex.getMessage().contains("átfedése"));
    }

    @Test
    void givenVehicleOffTheBoard_whenValidate_thenThrowsWithClearMessage() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(2, 11), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Coordinate(3, 8), 2, Orientation.HORIZONTAL)
        );
        BoardState board = new BoardState(6, 12, vehicles, new Coordinate(2, 11), new Coordinate(3, 0), true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
        assertTrue(ex.getMessage().contains("kilóg"));
    }

    @Test
    void givenMissingVehicleA_whenValidate_thenThrowsWithClearMessage() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('B', new Coordinate(3, 8), 2, Orientation.HORIZONTAL)
        );
        BoardState board = new BoardState(6, 12, vehicles, new Coordinate(2, 11), new Coordinate(3, 0), true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
        assertTrue(ex.getMessage().contains("'A'"));
    }

    @Test
    void givenMissingVehicleB_whenValidate_thenThrowsWithClearMessage() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL)
        );
        BoardState board = new BoardState(6, 12, vehicles, new Coordinate(2, 11), new Coordinate(3, 0), true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> validator.validate(board));
        assertTrue(ex.getMessage().contains("'B'"));
    }

    @Test
    void givenCellNotation_whenParseAndFormat_thenRoundTripsCorrectly() {
        Coordinate parsed = CoordinateNotation.parse("c3");
        assertEquals(new Coordinate(2, 2), parsed);
        assertEquals("c3", CoordinateNotation.format(parsed));
    }
}