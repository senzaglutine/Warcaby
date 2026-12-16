package checkers.network;

import checkers.model.Move;
import checkers.model.PieceColor;

public class MoveCommand {
    private final PieceColor player;
    private final Move move;

    public MoveCommand(PieceColor player, Move move) {
        if (player == null || move == null) {
            throw new IllegalArgumentException("Gracz oraz ruch nie mogą być puste.");
        }
        this.player = player;
        this.move = move;
    }

    public PieceColor getPlayer() {
        return player;
    }

    public Move getMove() {
        return move;
    }

    public String toProtocolMessage() {
        return Protocol.PREFIX_MOVE + MoveParser.format(move);
    }
}