package hu.unideb.inf.rushhour.model;

/**
 * 0-indexelt táblakoordináta (sor, oszlop).
 */
public record Coordinate(int row, int col) {

    public Coordinate move(Direction direction, int steps) {
        return new Coordinate(
                row + direction.getRowDelta() * steps,
                col + direction.getColDelta() * steps
        );
    }
}