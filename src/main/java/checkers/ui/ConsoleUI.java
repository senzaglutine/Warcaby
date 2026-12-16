package checkers.ui;

public class ConsoleUI {

    public void renderBoard(String serializedBoard) {
        if (serializedBoard == null) {
            throw new IllegalArgumentException("Dane planszy nie mogą być puste.");
        }

        String[] boardData = serializedBoard.split(";");
        if (boardData.length != 8) {
            throw new IllegalArgumentException("Niepoprawna liczba wierszy planszy.");
        }

        System.out.println("  A B C D E F G H");
        for (int row = 0; row < 8; row++) {
            String line = boardData[row];
            if (line.length() != 8) {
                throw new IllegalArgumentException("Niepoprawna długość wiersza planszy.");
            }

            int rowNumber = 8 - row;
            System.out.print(rowNumber + " ");
            for (int col = 0; col < 8; col++) {
                System.out.print(line.charAt(col) + " ");
            }
            System.out.println(rowNumber);
        }
        System.out.println("  A B C D E F G H");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}