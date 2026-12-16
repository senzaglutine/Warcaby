package checkers.network;

import checkers.model.Move;

public class MoveParser {

    public static Move parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Ruch nie może być pusty.");
        }

        String input = text.trim().toUpperCase();
        String[] parts = input.split("-");

        if (input.length() != 5 || parts.length != 2 || parts[0].length() != 2 || parts[1].length() != 2) {
            throw new IllegalArgumentException("Niepoprawny format ruchu: " + text);
        }

        int fromCol = parseCol(parts[0].charAt(0));
        int fromRow = parseRow(parts[0].charAt(1));
        int toCol = parseCol(parts[1].charAt(0));
        int toRow = parseRow(parts[1].charAt(1));

        return new Move(fromRow, fromCol, toRow, toCol);
    }

    public static String format(Move move) {
        if (move == null) {
            throw new IllegalArgumentException("Obiekt ruchu nie może być pusty.");
        }

        if (!isValidIndex(move.getFromRow()) || !isValidIndex(move.getFromCol())
                || !isValidIndex(move.getToRow()) || !isValidIndex(move.getToCol())) {
            throw new IllegalArgumentException("Współrzędne ruchu poza zakresem planszy.");
        }

        char fromCol = (char) ('A' + move.getFromCol());
        char fromRow = (char) ('8' - move.getFromRow());
        char toCol = (char) ('A' + move.getToCol());
        char toRow = (char) ('8' - move.getToRow());

        return "" + fromCol + fromRow + "-" + toCol + toRow;
    }

    private static int parseCol(char colChar) {
        if (colChar < 'A' || colChar > 'H') {
            throw new IllegalArgumentException("Niepoprawna kolumna: " + colChar);
        }
        return colChar - 'A';
    }

    private static int parseRow(char rowChar) {
        if (rowChar < '1' || rowChar > '8') {
            throw new IllegalArgumentException("Niepoprawny wiersz: " + rowChar);
        }
        return '8' - rowChar;
    }

    private static boolean isValidIndex(int index) {
        return index >= 0 && index <= 7;
    }
}