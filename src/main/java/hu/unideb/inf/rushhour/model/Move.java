package hu.unideb.inf.rushhour.model;

/**
 * Egyetlen lépést leíró értékobjektum.
 */
public record Move(char vehicleId, Direction direction, int steps) {

    public Move {
        if (steps < 1) {
            throw new IllegalArgumentException("A lépésszámnak legalább 1-nek kell lennie.");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Az irány nem lehet null.");
        }
    }
}