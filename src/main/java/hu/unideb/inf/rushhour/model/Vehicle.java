package hu.unideb.inf.rushhour.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Egy járművet reprezentáló megváltoztathatatlan értékobjektum.
 */
public record Vehicle(char id, Coordinate startPosition, int length, Orientation orientation) {

    public Vehicle {
        if (length < 1) {
            throw new IllegalArgumentException("A jármű hossza legalább 1 kell legyen.");
        }
        if (startPosition == null || orientation == null) {
            throw new IllegalArgumentException("A kezdőpozíció és az orientáció nem lehet null.");
        }
    }

    /**
     * Visszaadja a jármű által jelenleg elfoglalt összes koordinátát.
     */
    public List<Coordinate> getOccupiedCoordinates() {
        List<Coordinate> coordinates = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                coordinates.add(new Coordinate(startPosition.row(), startPosition.col() + i));
            } else {
                coordinates.add(new Coordinate(startPosition.row() + i, startPosition.col()));
            }
        }
        return List.copyOf(coordinates);
    }

    /**
     * Új járműpéldányt ad vissza az eltolt pozícióval (immutability).
     */
    public Vehicle withMovedPosition(Direction direction, int steps) {
        return new Vehicle(id, startPosition.move(direction, steps), length, orientation);
    }
}