package checkers.logic;

import checkers.model.Board;
import checkers.model.Field;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.Piece;
import checkers.model.PieceColor;

public class BasicMoveValidator implements MoveValidator {

    @Override
    public MoveResult validateAndExecute(Board board, PieceColor player, Move move) {
        if (board == null || player == null || move == null) {
            return MoveResult.error("Nieprawidłowe dane ruchu.");
        }

        int fromRow = move.getFromRow();
        int fromCol = move.getFromCol();
        int toRow = move.getToRow();
        int toCol = move.getToCol();

        if (!board.isInsideBoard(fromRow, fromCol) || !board.isInsideBoard(toRow, toCol)) {
            return MoveResult.error("Współrzędne wykraczają poza planszę.");
        }

        Field fromField = board.getField(fromRow, fromCol);
        Field toField = board.getField(toRow, toCol);

        if (!toField.isDark() || !toField.isEmpty()) {
            return MoveResult.error("Pole docelowe musi być ciemne i puste.");
        }

        if (fromField.isEmpty()) {
            return MoveResult.error("Na polu startowym nie ma piona.");
        }

        Piece piece = fromField.getPiece();
        if (piece.getColor() != player) {
            return MoveResult.error("Pion na polu startowym nie należy do gracza.");
        }

        int stepRow = toRow - fromRow;
        int stepCol = toCol - fromCol;

        if (Math.abs(stepCol) == 1) {
            if (player == PieceColor.WHITE && stepRow == -1) {
                fromField.setPiece(null);
                toField.setPiece(piece);
                return MoveResult.ok("Wykonano zwykły ruch.");
            }
            if (player == PieceColor.BLACK && stepRow == 1) {
                fromField.setPiece(null);
                toField.setPiece(piece);
                return MoveResult.ok("Wykonano zwykły ruch.");
            }
            return MoveResult.error("Zwykły ruch dozwolony jest tylko o 1 pole po przekątnej do przodu.");
        }

        if (Math.abs(stepRow) == 2 && Math.abs(stepCol) == 2) {
            int midRow = (fromRow + toRow) / 2;
            int midCol = (fromCol + toCol) / 2;
            Field midField = board.getField(midRow, midCol);

            if (midField.isEmpty() || midField.getPiece().getColor() == player) {
                return MoveResult.error("Brak piona przeciwnika na polu środkowym.");
            }

            midField.setPiece(null);
            fromField.setPiece(null);
            toField.setPiece(piece);
            return MoveResult.ok("Wykonano bicie.");
        }

        return MoveResult.error("Nieprawidłowy ruch.");
    }
}