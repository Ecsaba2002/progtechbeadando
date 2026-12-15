package hu.unideb.inf.rushhour.io;

import hu.unideb.inf.rushhour.model.Coordinate;

/**
 * A tábla betű-szám koordinátái (pl. "c3") és a 0-indexelt {@link Coordinate} közötti konverter.
 */
public final class CoordinateNotation {

    private CoordinateNotation() {
    }

    /**
     * Szöveges mezőjelölésből (pl. "c3") 0-indexelt koordinátát készít.
     */
    public static Coordinate parse(String cell) {
        if (cell == null || cell.isBlank()) {
            throw new IllegalArgumentException("A koordináta nem lehet üres.");
        }
        String trimmed = cell.trim().toLowerCase();
        if (trimmed.length() < 2) {
            throw new IllegalArgumentException("Érvénytelen koordináta formátum: " + cell);
        }

        char colChar = trimmed.charAt(0);
        if (colChar < 'a' || colChar > 'z') {
            throw new IllegalArgumentException("Érvénytelen oszlopjelölés: " + cell);
        }

        int rowNumber;
        try {
            rowNumber = Integer.parseInt(trimmed.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Érvénytelen sorszám a koordinátában: " + cell, e);
        }

        if (rowNumber < 1) {
            throw new IllegalArgumentException("A sorszámnak legalább 1-nek kell lennie: " + cell);
        }

        return new Coordinate(rowNumber - 1, colChar - 'a');
    }

    /**
     * 0-indexelt koordinátát betű-szám jelöléssé (pl. "c3") alakít.
     */
    public static String format(Coordinate coordinate) {
        if (coordinate == null || coordinate.row() < 0 || coordinate.col() < 0 || coordinate.col() > 25) {
            throw new IllegalArgumentException("A koordináta nem alakítható betű-szám formátumra: " + coordinate);
        }
        char colChar = (char) ('a' + coordinate.col());
        return colChar + String.valueOf(coordinate.row() + 1);
    }
}