package checkers.model;

public class Board {
    private final Field[][] fields = new Field[8][8];

    public Board() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                // Ciemne pole wystepuje dla nieparzystej sumy wspolrzednych (np. a1: row=7, col=0)
                boolean dark = (row + col) % 2 == 1;
                fields[row][col] = new Field(row, col, dark);
            }
        }
    }

    public Field getField(int row, int col) {
        if (!isInsideBoard(row, col)) {
            return null;
        }
        return fields[row][col];
    }

    public boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public int countPieces(PieceColor color) {
        int count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = fields[row][col].getPiece();
                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = fields[row][col].getPiece();
                if (piece == null) {
                    sb.append('.');
                } else if (piece.getColor() == PieceColor.WHITE) {
                    sb.append('w');
                } else {
                    sb.append('b');
                }
            }
            if (row < 7) {
                sb.append(';');
            }
        }
        return sb.toString();
    }
}