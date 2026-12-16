package checkers.logic;

import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {

    private MoveValidator moveValidator;
    private GameSession gameSession;

    @BeforeEach
    void setUp() {
        moveValidator = new BasicMoveValidator();
        gameSession = new GameSession(BoardFactory.createInitialBoard(), moveValidator);
    }

    private char getCell(GameSession session, int row, int col) {
        String[] rows = session.getBoardState().split(";");
        return rows[row].charAt(col);
    }

    @Test
    void shouldInitializeBoardWithTwelveWhiteAndTwelveBlackPiecesOnDarkFields() {
        int whiteCount = 0;
        int blackCount = 0;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                boolean isDarkField = (row + col) % 2 == 1;
                char cell = getCell(gameSession, row, col);

                if (!isDarkField) {
                    assertEquals('.', cell, "Jasne pole powinno być puste: (" + row + ", " + col + ")");
                } else if (cell == 'w') {
                    whiteCount++;
                } else if (cell == 'b') {
                    blackCount++;
                }
            }
        }

        assertEquals(12, whiteCount, "Na planszy powinno być dokładnie 12 białych pionów");
        assertEquals(12, blackCount, "Na planszy powinno być dokładnie 12 czarnych pionów");
        assertEquals(PieceColor.WHITE, gameSession.getCurrentTurn(), "Grę powinny rozpoczynać białe");
    }

    @Test
    void shouldAllowValidForwardMoveForRegularPiece() {
        Move forwardMove = new Move(5, 0, 4, 1);

        MoveResult result = gameSession.makeMove(PieceColor.WHITE, forwardMove);

        assertTrue(result.isValid(), "Poprawny ruch zwykłego piona do przodu powinien zostać zaakceptowany");
        assertEquals('.', getCell(gameSession, 5, 0), "Pole startowe powinno być puste po ruchu");
        assertEquals('w', getCell(gameSession, 4, 1), "Biały pion powinien znaleźć się na polu docelowym");
        assertEquals(PieceColor.BLACK, gameSession.getCurrentTurn(), "Po poprawnym ruchu tura powinna przejść na czarnego");
    }

    @Test
    void shouldRejectBackwardMoveWithoutCaptureForRegularPiece() {
        gameSession.makeMove(PieceColor.WHITE, new Move(5, 0, 4, 1));
        gameSession.makeMove(PieceColor.BLACK, new Move(2, 1, 3, 0));

        Move backwardMove = new Move(4, 1, 5, 0);
        MoveResult result = gameSession.makeMove(PieceColor.WHITE, backwardMove);

        assertFalse(result.isValid(), "Zwykły pion nie może ruszać się do tyłu bez bicia");
        assertEquals('w', getCell(gameSession, 4, 1), "Pion powinien pozostać na polu startowym");
        assertEquals('.', getCell(gameSession, 5, 0), "Pole docelowe powinno pozostać puste");
        assertEquals(PieceColor.WHITE, gameSession.getCurrentTurn(), "Tura nie powinna się zmienić po błędnym ruchu");
    }

    @Test
    void shouldRejectMoveWhenNotPlayersTurn() {
        Move blackOpeningMove = new Move(2, 1, 3, 0);

        MoveResult result = gameSession.makeMove(PieceColor.BLACK, blackOpeningMove);

        assertFalse(result.isValid(), "Czarny gracz nie może wykonać ruchu w turze białego");
        assertEquals('b', getCell(gameSession, 2, 1), "Czarny pion powinien pozostać na miejscu");
        assertEquals('.', getCell(gameSession, 3, 0), "Pole docelowe powinno pozostać puste");
        assertEquals(PieceColor.WHITE, gameSession.getCurrentTurn(), "Tura nadal powinna należeć do białego");
    }

    @Test
    void shouldAllowSingleForwardCaptureAndRemoveCapturedPiece() {
        gameSession.makeMove(PieceColor.WHITE, new Move(5, 2, 4, 3));
        gameSession.makeMove(PieceColor.BLACK, new Move(2, 5, 3, 4));

        Move forwardCapture = new Move(4, 3, 2, 5);
        MoveResult result = gameSession.makeMove(PieceColor.WHITE, forwardCapture);

        assertTrue(result.isValid(), "Pojedyncze bicie do przodu powinno być dozwolone");
        assertEquals('.', getCell(gameSession, 4, 3), "Pole startowe powinno być puste");
        assertEquals('.', getCell(gameSession, 3, 4), "Zbity czarny pion powinien zniknąć z planszy");
        assertEquals('w', getCell(gameSession, 2, 5), "Biały pion powinien wylądować za zbitym pionem");
    }

    @Test
    void shouldAllowSingleBackwardCaptureAndRemoveCapturedPiece() {
        gameSession.makeMove(PieceColor.WHITE, new Move(5, 2, 4, 3));
        gameSession.makeMove(PieceColor.BLACK, new Move(2, 1, 3, 2));
        gameSession.makeMove(PieceColor.WHITE, new Move(4, 3, 3, 4));
        gameSession.makeMove(PieceColor.BLACK, new Move(3, 2, 4, 3));

        Move backwardCapture = new Move(3, 4, 5, 2);
        MoveResult result = gameSession.makeMove(PieceColor.WHITE, backwardCapture);

        assertTrue(result.isValid(), "Pojedyncze bicie do tyłu powinno być dozwolone");
        assertEquals('.', getCell(gameSession, 3, 4), "Pole startowe powinno być puste");
        assertEquals('.', getCell(gameSession, 4, 3), "Zbity czarny pion powinien zniknąć z planszy");
        assertEquals('w', getCell(gameSession, 5, 2), "Biały pion powinien wylądować na polu za zbitym pionem");
    }

    @Test
    void shouldRejectCaptureOfOwnPiece() {
        gameSession.makeMove(PieceColor.WHITE, new Move(5, 2, 4, 3));
        gameSession.makeMove(PieceColor.BLACK, new Move(2, 1, 3, 0));

        Move ownPieceCaptureAttempt = new Move(5, 4, 3, 2);
        MoveResult result = gameSession.makeMove(PieceColor.WHITE, ownPieceCaptureAttempt);

        assertFalse(result.isValid(), "Próba przeskoczenia i zbicia własnego piona musi zostać odrzucona");
        assertEquals('w', getCell(gameSession, 5, 4), "Atakujący pion powinien pozostać na miejscu");
        assertEquals('w', getCell(gameSession, 4, 3), "Własny pion nie może zostać usunięty z planszy");
        assertEquals('.', getCell(gameSession, 3, 2), "Pole docelowe powinno pozostać puste");
    }

    @Test
    void shouldRejectJumpOntoOccupiedField() {
        gameSession.makeMove(PieceColor.WHITE, new Move(5, 2, 4, 3));
        gameSession.makeMove(PieceColor.BLACK, new Move(2, 3, 3, 4));

        Move jumpOntoOccupiedField = new Move(4, 3, 2, 5);
        MoveResult result = gameSession.makeMove(PieceColor.WHITE, jumpOntoOccupiedField);

        assertFalse(result.isValid(), "Skok na zajęte pole docelowe podczas bicia musi zostać odrzucony");
        assertEquals('w', getCell(gameSession, 4, 3), "Biały pion powinien pozostać na polu startowym");
        assertEquals('b', getCell(gameSession, 3, 4), "Czarny pion na środku nie powinien zostać zbity");
        assertEquals('b', getCell(gameSession, 2, 5), "Pion blokujący pole docelowe powinien pozostać nietknięty");
    }
}