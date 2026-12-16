package checkers.logic;

import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.PieceColor;

public interface GameEngine {

    MoveResult makeMove(PieceColor player, Move move);

    // Format: 8 wierszy oddzielonych ';', każdy po 8 znaków ('w' = biały pion, 'b' = czarny pion, '.' = puste pole)
    String getBoardState();

    PieceColor getCurrentTurn();

    boolean isGameOver();

    PieceColor getWinner();
}