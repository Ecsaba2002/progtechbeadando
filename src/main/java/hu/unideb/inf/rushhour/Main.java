package hu.unideb.inf.rushhour;

import hu.unideb.inf.rushhour.db.ScoreRepository;
import hu.unideb.inf.rushhour.io.BoardFileLoader;
import hu.unideb.inf.rushhour.io.BoardFileSaver;
import hu.unideb.inf.rushhour.io.DefaultBoardFactory;
import hu.unideb.inf.rushhour.service.AiPlayer;
import hu.unideb.inf.rushhour.service.GameEngine;
import hu.unideb.inf.rushhour.ui.BoardRenderer;
import hu.unideb.inf.rushhour.ui.Game;
import java.util.Random;
import java.util.Scanner;

/**
 * Az alkalmazás belépési pontja.
 */
public class Main {

    public static void main(String[] args) {
        GameEngine gameEngine = new GameEngine();
        AiPlayer aiPlayer = new AiPlayer(gameEngine, new Random());
        BoardFileLoader fileLoader = new BoardFileLoader(new DefaultBoardFactory());
        BoardFileSaver fileSaver = new BoardFileSaver();
        ScoreRepository scoreRepository = new ScoreRepository("jdbc:h2:./rushhour_scores");
        BoardRenderer renderer = new BoardRenderer();
        Scanner scanner = new Scanner(System.in);

        Game game = new Game(
                gameEngine,
                aiPlayer,
                fileLoader,
                fileSaver,
                scoreRepository,
                renderer,
                scanner
        );
        game.start();
    }
}