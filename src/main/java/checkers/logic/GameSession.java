package checkers.logic;

import checkers.model.Board;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.PieceColor;

public class GameSession implements GameEngine {
    private final Board board;
    private final MoveValidator validator;
    private PieceColor currentTurn;
    private boolean gameOver;
    private PieceColor winner;

    public GameSession(Board board, MoveValidator validator) {
        this.board = board;
        this.validator = validator;
        this.currentTurn = PieceColor.WHITE;
        this.gameOver = false;
        this.winner = null;
    }

    public GameSession(MoveValidator validator) {
        this(BoardFactory.createInitialBoard(), validator);
    }

    public GameSession() {
        this(BoardFactory.createInitialBoard(), new BasicMoveValidator());
    }

    @Override
    public synchronized MoveResult makeMove(PieceColor player, Move move) {
        if (gameOver) {
            return MoveResult.error("Gra została już zakończona.");
        }

        if (player == null || player != currentTurn) {
            return MoveResult.error("Teraz jest tura drugiego gracza.");
        }

        MoveResult result = validator.validateAndExecute(board, player, move);
        if (!result.isValid()) {
            return result;
        }

        PieceColor opponent = (player == PieceColor.WHITE) ? PieceColor.BLACK : PieceColor.WHITE;
        currentTurn = opponent;

        if (board.countPieces(opponent) == 0) {
            gameOver = true;
            winner = player;
        } else if (board.countPieces(player) == 0) {
            gameOver = true;
            winner = opponent;
        }

        return result;
    }

    @Override
    public synchronized String getBoardState() {
        return board.serialize();
    }

    @Override
    public synchronized PieceColor getCurrentTurn() {
        return currentTurn;
    }

    @Override
    public synchronized boolean isGameOver() {
        return gameOver;
    }

    @Override
    public synchronized PieceColor getWinner() {
        return winner;
    }
}