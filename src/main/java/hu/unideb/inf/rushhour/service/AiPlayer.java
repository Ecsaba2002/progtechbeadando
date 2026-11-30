package hu.unideb.inf.rushhour.service;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Move;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Véletlenszerű lépéseket választó gépi ellenfél.
 */
public class AiPlayer {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiPlayer.class);

    private final GameEngine gameEngine;
    private final Random random;

    public AiPlayer(GameEngine gameEngine, Random random) {
        this.gameEngine = gameEngine;
        this.random = random;
    }

    /**
     * Véletlenszerűen kiválaszt egy mozgatható járművet, majd annak egy érvényes lépését.
     */
    public Optional<Move> chooseMove(BoardState state) {
        List<Vehicle> candidates = new ArrayList<>(state.vehicles());
        Collections.shuffle(candidates, random);

        for (Vehicle vehicle : candidates) {
            List<Move> validMoves = gameEngine.getValidMovesForVehicle(state, vehicle);
            if (!validMoves.isEmpty()) {
                Move chosen = validMoves.get(random.nextInt(validMoves.size()));
                LOGGER.info("AI lépést választott: {}", chosen);
                return Optional.of(chosen);
            }
        }

        LOGGER.warn("Az AI nem talált egyetlen érvényes lépést sem.");
        return Optional.empty();
    }
}