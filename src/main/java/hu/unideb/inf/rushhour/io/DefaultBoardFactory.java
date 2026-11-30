package hu.unideb.inf.rushhour.io;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.List;

/**
 * Alapértelmezett, beégetett kezdőpályát előállító osztály.
 */
public class DefaultBoardFactory {

    /**
     * Létrehoz egy szabványos 6x12-es kétszemélyes kezdőpályát.
     */
    public BoardState createDefaultBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Coordinate(3, 9), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Coordinate(1, 4), 3, Orientation.VERTICAL),
                new Vehicle('D', new Coordinate(2, 7), 3, Orientation.VERTICAL),
                new Vehicle('E', new Coordinate(0, 2), 2, Orientation.VERTICAL),
                new Vehicle('F', new Coordinate(4, 5), 2, Orientation.HORIZONTAL),
                new Vehicle('G', new Coordinate(1, 10), 2, Orientation.VERTICAL)
        );

        return new BoardState(
                6,
                12,
                vehicles,
                new Coordinate(2, 11),
                new Coordinate(3, 0),
                true
        );
    }
}