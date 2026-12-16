package checkers.logic;

import checkers.model.Board;
import checkers.model.Field;
import checkers.model.Piece;
import checkers.model.PieceColor;

public class BoardFactory {

    public static Board createInitialBoard() {
        Board board = new Board();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Field field = board.getField(row, col);
                if (field.isDark()) {
                    // Czarne piony zajmuja 3 gorne rzedy (0-2), biale 3 dolne rzedy (5-7)
                    if (row < 3) {
                        field.setPiece(new Piece(PieceColor.BLACK));
                    } else if (row > 4) {
                        field.setPiece(new Piece(PieceColor.WHITE));
                    }
                }
            }
        }

        return board;
    }
}