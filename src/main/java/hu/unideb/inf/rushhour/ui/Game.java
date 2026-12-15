package hu.unideb.inf.rushhour.ui;

import hu.unideb.inf.rushhour.db.PlayerScore;
import hu.unideb.inf.rushhour.db.ScoreRepository;
import hu.unideb.inf.rushhour.io.BoardFileLoader;
import hu.unideb.inf.rushhour.io.BoardFileSaver;
import hu.unideb.inf.rushhour.io.CoordinateNotation;
import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Direction;
import hu.unideb.inf.rushhour.model.Move;
import hu.unideb.inf.rushhour.model.Orientation;
import hu.unideb.inf.rushhour.model.Vehicle;
import hu.unideb.inf.rushhour.service.AiPlayer;
import hu.unideb.inf.rushhour.service.GameEngine;
import hu.unideb.inf.rushhour.service.Winner;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * A parancssori felhasználói interakciókat és a játékciklust vezérlő osztály.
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
            System.out.println("Figyelmeztetés: " + startupResult.errorMessage()
                    + " Az alapértelmezett pálya került betöltésre.");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n1. Játék indítása");
            System.out.println("2. Pálya betöltése fájlból");
            System.out.println("3. High Score táblázat");
            System.out.println("4. Kilépés");
            System.out.print("Válassz menüpontot: ");

            Optional<String> choiceOpt = readLine();
            if (choiceOpt.isEmpty()) {
                System.out.println("\nBemenet vége (EOF), kilépés...");
                break;
            }

            String choice = choiceOpt.get();
            switch (choice) {
                case "1" -> playMatch(currentBoard);
                case "2" -> {
                    System.out.print("Add meg a betöltendő fájl nevét/útvonalát: ");
                    Optional<String> pathOpt = readLine();
                    if (pathOpt.isEmpty()) {
                        System.out.println("\nBemenet vége (EOF), kilépés...");
                        running = false;
                        break;
                    }
                    BoardFileLoader.LoadResult loadResult = fileLoader.loadOrDefault(Path.of(pathOpt.get()));
                    currentBoard = loadResult.boardState();
                    if (loadResult.fallbackUsed()) {
                        System.out.println("A pálya betöltése sikertelen: " + loadResult.errorMessage()
                                + " Az alapértelmezett pálya került betöltésre.");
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

    private Optional<String> readLine() {
        if (!scanner.hasNextLine()) {
            return Optional.empty();
        }
        return Optional.of(scanner.nextLine().trim());
    }

    private void playMatch(BoardState initialBoard) {
        System.out.print("Add meg a játékosneved: ");
        Optional<String> nameOpt = readLine();
        if (nameOpt.isEmpty()) {
            System.out.println("\nBemenet vége (EOF), kilépés...");
            return;
        }
        String playerName = nameOpt.get().isEmpty() ? "Játékos" : nameOpt.get();

        BoardState state = initialBoard;
        System.out.println("\nParancsok: <JÁRMŰ> <IRÁNY: UP/DOWN/LEFT/RIGHT> <LÉPÉSSZÁM> (pl. A RIGHT 2)");
        System.out.println("      vagy: <JÁRMŰ> <CÉLMEZŐ> (pl. A d3)");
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
            Optional<String> inputOpt = readLine();
            if (inputOpt.isEmpty()) {
                System.out.println("\nBemenet vége (EOF), kilépés...");
                return Optional.empty();
            }
            String input = inputOpt.get();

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
                Move move = parseMove(state, input);
                if (gameEngine.isValidMove(state, move)) {
                    return Optional.of(gameEngine.applyMove(state, move));
                }
                System.out.println("Szabálytalan lépés! Ellenőrizd az irányt, a határokat és az akadályokat.");
            } catch (IllegalArgumentException e) {
                System.out.println("Hibás formátum! Példa: A RIGHT 2 vagy A d3");
            }
        }
    }

    private Move parseMove(BoardState state, String input) {
        String[] parts = input.split("\\s+");
        if (parts[0].length() != 1) {
            throw new IllegalArgumentException("Hibás járműazonosító.");
        }
        char vehicleId = Character.toUpperCase(parts[0].charAt(0));

        if (parts.length == 2) {
            Coordinate target = CoordinateNotation.parse(parts[1]);
            return resolveCellMove(state, vehicleId, target);
        }

        if (parts.length == 3) {
            Direction direction = Direction.valueOf(parts[1].toUpperCase());
            int steps = Integer.parseInt(parts[2]);
            return new Move(vehicleId, direction, steps);
        }

        throw new IllegalArgumentException("Hibás bemenet.");
    }

    private Move resolveCellMove(BoardState state, char vehicleId, Coordinate target) {
        Vehicle vehicle = state.findVehicleById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Ismeretlen jármű: " + vehicleId));

        int startRow = vehicle.startPosition().row();
        int startCol = vehicle.startPosition().col();

        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            if (target.row() != startRow) {
                throw new IllegalArgumentException("A vízszintes jármű csak a saját sorában mozoghat.");
            }
            int endCol = startCol + vehicle.length() - 1;
            if (target.col() < startCol) {
                return new Move(vehicleId, Direction.LEFT, startCol - target.col());
            }
            if (target.col() > endCol) {
                return new Move(vehicleId, Direction.RIGHT, target.col() - endCol);
            }
            throw new IllegalArgumentException("A jármű már ezen a mezőn áll.");
        } else {
            if (target.col() != startCol) {
                throw new IllegalArgumentException("A függőleges jármű csak a saját oszlopában mozoghat.");
            }
            int endRow = startRow + vehicle.length() - 1;
            if (target.row() < startRow) {
                return new Move(vehicleId, Direction.UP, startRow - target.row());
            }
            if (target.row() > endRow) {
                return new Move(vehicleId, Direction.DOWN, target.row() - endRow);
            }
            throw new IllegalArgumentException("A jármű már ezen a mezőn áll.");
        }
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