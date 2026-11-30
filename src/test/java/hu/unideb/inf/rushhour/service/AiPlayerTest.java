package hu.unideb.inf.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Direction;
import hu.unideb.inf.rushhour.model.Move;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AiPlayerTest {

    @Mock
    private Random mockRandom;

    @Test
    void testChooseMoveReturnsValidMove() {
        GameEngine engine = new GameEngine();
        when(mockRandom.nextInt(anyInt())).thenReturn(0);

        AiPlayer aiPlayer = new AiPlayer(engine, mockRandom);
        BoardState state = new BoardState(
                6, 6,
                List.of(new Vehicle('B', new Coordinate(3, 3), 2, Orientation.HORIZONTAL)),
                new Coordinate(2, 5),
                new Coordinate(3, 0),
                false
        );

        Optional<Move> chosen = aiPlayer.chooseMove(state);
        assertTrue(chosen.isPresent());
        assertEquals('B', chosen.get().vehicleId());
        assertEquals(Direction.LEFT, chosen.get().direction());
    }

    @Test
    void testChooseMoveWhenNoMovesAvailable() {
        GameEngine engine = new GameEngine();
        AiPlayer aiPlayer = new AiPlayer(engine, new Random(42));
        BoardState blockedBoard = new BoardState(
                1, 2,
                List.of(new Vehicle('C', new Coordinate(0, 0), 2, Orientation.HORIZONTAL)),
                new Coordinate(0, 1),
                new Coordinate(0, 0),
                false
        );

        Optional<Move> chosen = aiPlayer.chooseMove(blockedBoard);
        assertTrue(chosen.isEmpty());
    }
}