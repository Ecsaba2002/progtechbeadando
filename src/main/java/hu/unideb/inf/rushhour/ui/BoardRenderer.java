package hu.unideb.inf.rushhour.ui;

import hu.unideb.inf.rushhour.model.BoardState;
import hu.unideb.inf.rushhour.model.Coordinate;
import hu.unideb.inf.rushhour.model.Vehicle;

/**
 * A játéktábla konzolos megjelenítéséért felelős osztály.
 */
public class BoardRenderer {

    /**
     * Formázott szövegként adja vissza a tábla aktuális állását (betűzött oszlopokkal és számozott sorokkal).
     */
    public String render(BoardState state) {
        char[][] grid = new char[state.rows()][state.cols()];
        for (int r = 0; r < state.rows(); r++) {
            for (int c = 0; c < state.cols(); c++) {
                grid[r][c] = '.';
            }
        }

        for (Vehicle v : state.vehicles()) {
            for (Coordinate c : v.getOccupiedCoordinates()) {
                if (c.row() >= 0 && c.row() < state.rows() && c.col() >= 0 && c.col() < state.cols()) {
                    grid[c.row()][c.col()] = Character.toUpperCase(v.id());
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n    ");
        for (int c = 0; c < state.cols(); c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append("\n   +").append("-".repeat(state.cols() * 2 + 1)).append("+\n");

        for (int r = 0; r < state.rows(); r++) {
            String leftBorder = isExitAt(state.exitB(), r, 0) ? "< " : "| ";
            String rightBorder = isExitAt(state.exitA(), r, state.cols() - 1) ? ">" : "|";

            sb.append(String.format("%2d %s", r + 1, leftBorder));
            for (int c = 0; c < state.cols(); c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append(rightBorder).append('\n');
        }

        sb.append("   +").append("-".repeat(state.cols() * 2 + 1)).append("+\n");
        sb.append("Jelmagyarázat: [A] Te (kijárat: >), [B] AI (kijárat: <)\n");
        return sb.toString();
    }

    private boolean isExitAt(Coordinate exit, int row, int col) {
        return exit != null && exit.row() == row && exit.col() == col;
    }
}