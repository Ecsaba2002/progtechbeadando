package hu.unideb.inf.rushhour.ui;

import hu.unideb.inf.rushhour.db.PlayerScore;
import hu.unideb.inf.rushhour.db.ScoreRepository;
import hu.unideb.inf.rushhour.io.BoardFileLoader;
import hu.unideb.inf.rushhour.io.BoardFileSaver;
import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Direction;
import hu.unideb.inf.rushhour.model.Move;
import hu.unideb.inf.rushhour.service.AiPlayer;
import hu.unideb.inf.rushhour.service.GameEngine;
import hu.unideb.inf.rushhour.service.Winner;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * A parancssori felhasználói interakciókat és a játékciklust vezérrlő osztály.
 */
public class Game {

    private final GameEngine gameEngine;
    private final AiPlayer aiPlayer;
    private final BoardFileLoader fileLoader;
    private final BoardFileSaver fileSaver;
    private final ScoreRepository scoreRepository;
    private final BoardRenderer renderer;
    private final Scanner scanner;

    public Game(
            GameEngine gameEngine,
            AiPlayer aiPlayer,
            BoardFileLoader fileLoader,
            BoardFileSaver fileSaver,
            ScoreRepository scoreRepository,
            BoardRenderer renderer,
            Scanner scanner
    ) {
        this.gameEngine = gameEngine;
        this.aiPlayer = aiPlayer;
        this.fileLoader = fileLoader;
        this.fileSaver = fileSaver;
        this.scoreRepository = scoreRepository;
        this.renderer = renderer;
        this.scanner = scanner;
    }

    /**
     * Elindítja az alkalmazás főmenüjét és a játékmenetet.
     */
    public void start() {
        System.out.println("=== RUSH HOUR NxM ===");
        BoardFileLoader.LoadResult startupResult = fileLoader.loadFromResource("/board.txt");
        BoardState currentBoard = startupResult.boardState();
        if (startupResult.fallbackUsed()) {
            System.out.println("Figyelmeztetés: A kezdőpálya nem található, az alapértelmezett pálya betöltve.");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n1. Játék indítása");
            System.out.println("2. Pálya betöltése fájlból");
            System.out.println("3. High Score táblázat");
            System.out.println("4. Kilépés");
            System.out.print("Válassz menüpontot: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> playMatch(currentBoard);
                case "2" -> {
                    System.out.print("Add meg a betöltendő fájl nevét/útvonalát: ");
                    String pathStr = scanner.nextLine().trim();
                    BoardFileLoader.LoadResult loadResult = fileLoader.loadOrDefault(Path.of(pathStr));
                    currentBoard = loadResult.boardState();
                    if (loadResult.fallbackUsed()) {
                        System.out.println("A fájl betöltése sikertelen, az alapértelmezett pálya került betöltésre.");
                    } else {
                        System.out.println("Pálya betöltve!");
                    }
                }
                case "3" -> printHighScores();
                case "4" -> {
                    running = false;
                    System.out.println("Viszlát!");
                }
                default -> System.out.println("Érvénytelen választás, próbáld újra.");
            }
        }
    }

    private void playMatch(BoardState initialBoard) {
        System.out.print("Add meg a játékosneved: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Játékos";
        }

        BoardState state = initialBoard;
        System.out.println("\nParancsok: <JÁRMŰ> <IRÁNY: UP/DOWN/LEFT/RIGHT> <LÉPÉSSZÁM> (pl. A RIGHT 2)");
        System.out.println("Mentéshez: save <fájlnév> | Feladáshoz: exit");

        while (true) {
            System.out.println(renderer.render(state));

            Winner winner = gameEngine.checkWinner(state);
            if (winner != Winner.NONE) {
                handleGameOver(winner, playerName);
                break;
            }

            if (state.humanTurn()) {
                Optional<BoardState> nextState = handleHumanTurn(state);
                if (nextState.isEmpty()) {
                    System.out.println("Kiléptél a meccsből.");
                    break;
                }
                state = nextState.get();
            } else {
                Optional<Move> aiMove = aiPlayer.chooseMove(state);
                if (aiMove.isEmpty()) {
                    System.out.println("A gép nem tud lépni, döntetlen!");
                    break;
                }
                Move move = aiMove.get();
                System.out.printf("AI lépése: %c %s %d%n", move.vehicleId(), move.direction(), move.steps());
                state = gameEngine.applyMove(state, move);
            }
        }
    }

    private Optional<BoardState> handleHumanTurn(BoardState state) {
        while (true) {
            System.out.print("Te következel > ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                return Optional.empty();
            }

            if (input.toLowerCase().startsWith("save ")) {
                String fileName = input.substring(5).trim();
                try {
                    fileSaver.save(state, Path.of(fileName));
                    System.out.println("Aktuális állás elmentve: " + fileName);
                } catch (IOException e) {
                    System.out.println("Hiba a mentés során: " + e.getMessage());
                }
                continue;
            }

            try {
                Move move = parseMove(input);
                if (gameEngine.isValidMove(state, move)) {
                    return Optional.of(gameEngine.applyMove(state, move));
                }
                System.out.println("Szabálytalan lépés! Ellenőrizd az irányt, a határokat és az akadályokat.");
            } catch (IllegalArgumentException e) {
                System.out.println("Hibás formátum! Példa: A RIGHT 2");
            }
        }
    }

    private Move parseMove(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length != 3 || parts[0].length() != 1) {
            throw new IllegalArgumentException("Hibás bemenet.");
        }
        char vehicleId = Character.toUpperCase(parts[0].charAt(0));
        Direction direction = Direction.valueOf(parts[1].toUpperCase());
        int steps = Integer.parseInt(parts[2]);
        return new Move(vehicleId, direction, steps);
    }

    private void handleGameOver(Winner winner, String playerName) {
        if (winner == Winner.HUMAN) {
            System.out.println("GRATULÁLOK, " + playerName + "! Megnyerted a játékot!");
            scoreRepository.recordWin(playerName);
        } else {
            System.out.println("A gépi játékos (B) kijutott! Vesztettél.");
            scoreRepository.recordWin("AI");
        }
    }

    private void printHighScores() {
        List<PlayerScore> scores = scoreRepository.getTopScores();
        System.out.println("\n=== HIGH SCORE TÁBLÁZAT ===");
        if (scores.isEmpty()) {
            System.out.println("Még nincs rögzített győzelem.");
            return;
        }
        System.out.printf("%-4s %-20s %s%n", "#", "Játékos", "Győzelmek");
        System.out.println("-".repeat(36));
        for (int i = 0; i < scores.size(); i++) {
            PlayerScore score = scores.get(i);
            System.out.printf("%-4d %-20s %d%n", i + 1, score.playerName(), score.wins());
        }
    }
}