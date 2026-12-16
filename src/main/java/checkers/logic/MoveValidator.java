package checkers.logic;

import checkers.model.Board;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.PieceColor;

public interface MoveValidator {
    MoveResult validateAndExecute(Board board, PieceColor player, Move move);
}