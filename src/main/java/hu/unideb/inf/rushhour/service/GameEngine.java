package hu.unideb.inf.rushhour.service;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Direction;
import hu.unideb.inf.rushhour.model.Move;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A Rush Hour NxM játék üzleti logikáját és szabályrendszerét megvalósító osztály.
 */
public class GameEngine {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameEngine.class);

    /**
     * Ellenőrzi, hogy az adott lépés szabályos-e az aktuális táblaálláson.
     */
    public boolean isValidMove(BoardState state, Move move) {
        if (state == null || move == null) {
            return false;
        }

        Optional<Vehicle> vehicleOpt = state.findVehicleById(move.vehicleId());
        if (vehicleOpt.isEmpty()) {
            return false;
        }

        Vehicle vehicle = vehicleOpt.get();
        if (!matchesOrientation(vehicle.orientation(), move.direction())) {
            return false;
        }

        Set<Coordinate> occupiedByOthers = getOtherOccupiedCoordinates(state, vehicle.id());

        for (int step = 1; step <= move.steps(); step++) {
            Vehicle steppedVehicle = vehicle.withMovedPosition(move.direction(), step);
            List<Coordinate> coords = steppedVehicle.getOccupiedCoordinates();

            // Győztes kilépés ellenőrzése: ha céljármű a saját kijáratán lép ki
            if (isExitingThroughOwnExit(state, vehicle.id(), coords)) {
                return step == move.steps();
            }

            for (Coordinate c : coords) {
                if (!isWithinBounds(state, c)) {
                    return false;
                }
                if (occupiedByOthers.contains(c)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Végrehajt egy érvényes lépést, és visszaadja az új táblaállapotot.
     */
    public BoardState applyMove(BoardState state, Move move) {
        if (!isValidMove(state, move)) {
            throw new IllegalArgumentException("Érvénytelen lépés: " + move);
        }

        char targetId = Character.toUpperCase(move.vehicleId());
        List<Vehicle> updatedVehicles = new ArrayList<>(state.vehicles().size());

        for (Vehicle v : state.vehicles()) {
            if (Character.toUpperCase(v.id()) == targetId) {
                updatedVehicles.add(v.withMovedPosition(move.direction(), move.steps()));
            } else {
                updatedVehicles.add(v);
            }
        }

        LOGGER.debug("Lépés végrehajtva: {} {} {}", targetId, move.direction(), move.steps());
        return new BoardState(
                state.rows(),
                state.cols(),
                updatedVehicles,
                state.exitA(),
                state.exitB(),
                !state.humanTurn()
        );
    }

    /**
     * Ellenőrzi, hogy valamelyik játékos megnyerte-e a játékot.
     */
    public Winner checkWinner(BoardState state) {
        Optional<Vehicle> carA = state.findVehicleById('A');
        if (carA.isPresent() && hasReachedOrExited(state, carA.get(), state.exitA())) {
            return Winner.HUMAN;
        }

        Optional<Vehicle> carB = state.findVehicleById('B');
        if (carB.isPresent() && hasReachedOrExited(state, carB.get(), state.exitB())) {
            return Winner.AI;
        }

        return Winner.NONE;
    }

    /**
     * Visszaadja az adott jármű összes lehetséges érvényes lépését.
     */
    public List<Move> getValidMovesForVehicle(BoardState state, Vehicle vehicle) {
        List<Move> validMoves = new ArrayList<>();
        Direction[] directions = (vehicle.orientation() == Orientation.HORIZONTAL)
                ? new Direction[]{Direction.LEFT, Direction.RIGHT}
                : new Direction[]{Direction.UP, Direction.DOWN};

        int maxSteps = Math.max(state.rows(), state.cols());
        for (Direction dir : directions) {
            for (int steps = 1; steps <= maxSteps; steps++) {
                Move candidate = new Move(vehicle.id(), dir, steps);
                if (isValidMove(state, candidate)) {
                    validMoves.add(candidate);
                } else {
                    break;
                }
            }
        }
        return validMoves;
    }

    private boolean matchesOrientation(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private boolean isWithinBounds(BoardState state, Coordinate c) {
        return c.row() >= 0 && c.row() < state.rows()
                && c.col() >= 0 && c.col() < state.cols();
    }

    private Set<Coordinate> getOtherOccupiedCoordinates(BoardState state, char excludedId) {
        Set<Coordinate> occupied = new HashSet<>();
        char upperExcluded = Character.toUpperCase(excludedId);
        for (Vehicle v : state.vehicles()) {
            if (Character.toUpperCase(v.id()) != upperExcluded) {
                occupied.addAll(v.getOccupiedCoordinates());
            }
        }
        return occupied;
    }

    private boolean isExitingThroughOwnExit(BoardState state, char vehicleId, List<Coordinate> coords) {
        char upperId = Character.toUpperCase(vehicleId);
        Coordinate exit = (upperId == 'A') ? state.exitA() : (upperId == 'B' ? state.exitB() : null);
        if (exit == null) {
            return false;
        }

        boolean touchesExit = coords.contains(exit);
        boolean oneStepOut = coords.stream().anyMatch(c -> !isWithinBounds(state, c));
        boolean restInside = coords.stream().allMatch(c ->
                (c.row() >= -1 && c.row() <= state.rows()) && (c.col() >= -1 && c.col() <= state.cols())
        );

        return touchesExit && oneStepOut && restInside;
    }

    private boolean hasReachedOrExited(BoardState state, Vehicle vehicle, Coordinate exit) {
        if (exit == null) {
            return false;
        }
        List<Coordinate> coords = vehicle.getOccupiedCoordinates();
        boolean onExit = coords.contains(exit);
        boolean exited = coords.stream().anyMatch(c -> !isWithinBounds(state, c));
        return onExit && exited;
    }
}