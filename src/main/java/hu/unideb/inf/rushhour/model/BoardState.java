package hu.unideb.inf.rushhour.model;

import java.util.List;
import java.util.Optional;

/**
 * A játéktábla teljes pillanatnyi állapotát tároló megváltoztathatatlan objektum.
 */
public record BoardState(
        int rows,
        int cols,
        List<Vehicle> vehicles,
        Coordinate exitA,
        Coordinate exitB,
        boolean humanTurn
) {

    public BoardState {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("A tábla méreteinek pozitívnak kell lenniük.");
        }
        vehicles = List.copyOf(vehicles);
    }

    public Optional<Vehicle> findVehicleById(char id) {
        char upperId = Character.toUpperCase(id);
        return vehicles.stream()
                .filter(v -> Character.toUpperCase(v.id()) == upperId)
                .findFirst();
    }
}