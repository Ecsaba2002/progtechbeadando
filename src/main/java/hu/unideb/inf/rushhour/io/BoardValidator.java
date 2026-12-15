package hu.unideb.inf.rushhour.io;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Betöltött játékállások szabályosságát ellenőrző validátor.
 */
public class BoardValidator {

    /**
     * Ellenőrzi, hogy a pálya érvényes-e (van A és B jármű, nincs kilógó vagy átfedő autó).
     *
     * @throws IllegalArgumentException ha a pálya bármely szabályt sért
     */
    public void validate(BoardState state) {
        if (state == null) {
            throw new IllegalArgumentException("A pálya állapota nem lehet null.");
        }
        if (state.vehicles().isEmpty()) {
            throw new IllegalArgumentException("A pálya nem tartalmaz járműveket.");
        }
        if (state.findVehicleById('A').isEmpty()) {
            throw new IllegalArgumentException("Hiányzik az 'A' (játékos) jármű a pályáról.");
        }
        if (state.findVehicleById('B').isEmpty()) {
            throw new IllegalArgumentException("Hiányzik a 'B' (AI) jármű a pályáról.");
        }

        validateExit(state, state.exitA(), "A");
        validateExit(state, state.exitB(), "B");

        Set<Character> seenIds = new HashSet<>();
        Map<Coordinate, Character> occupied = new HashMap<>();

        for (Vehicle vehicle : state.vehicles()) {
            char normalizedId = Character.toUpperCase(vehicle.id());
            if (!seenIds.add(normalizedId)) {
                throw new IllegalArgumentException("Duplikált jármű azonosító a pályán: " + normalizedId);
            }

            for (Coordinate coord : vehicle.getOccupiedCoordinates()) {
                if (coord.row() < 0 || coord.row() >= state.rows()
                        || coord.col() < 0 || coord.col() >= state.cols()) {
                    throw new IllegalArgumentException(
                            "A(z) '" + normalizedId + "' jármű kilóg a tábla határain kívülre.");
                }

                Character existing = occupied.putIfAbsent(coord, normalizedId);
                if (existing != null) {
                    throw new IllegalArgumentException(
                            "Járművek átfedése a(z) " + CoordinateNotation.format(coord)
                                    + " mezőn ('" + existing + "' és '" + normalizedId + "').");
                }
            }
        }
    }

    private void validateExit(BoardState state, Coordinate exit, String label) {
        if (exit == null || exit.row() < 0 || exit.row() >= state.rows()
                || exit.col() < 0 || exit.col() >= state.cols()) {
            throw new IllegalArgumentException("Érvénytelen kijárat koordináta (" + label + ").");
        }
    }
}