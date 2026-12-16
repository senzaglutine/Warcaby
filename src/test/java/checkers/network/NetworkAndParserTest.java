package checkers.network;

import checkers.model.Move;
import checkers.model.PieceColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NetworkAndParserTest {

    @Mock
    private GameServer gameServer;

    @Mock
    private Socket socket;

    @Test
    void shouldParseValidUpperCaseMove() {
        Move move = MoveParser.parse("A3-B4");

        assertNotNull(move);
        assertEquals("A3-B4", MoveParser.format(move));
    }

    @Test
    void shouldParseValidLowerCaseMove() {
        Move move = MoveParser.parse("c3-d4");

        assertNotNull(move);
        assertEquals("C3-D4", MoveParser.format(move));
    }

    @Test
    void shouldRejectInvalidMoveStrings() {
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("Z9-A1"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("A3B4"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(null));
    }

    @Test
    void shouldHandleValidAndInvalidMoveCommandsInClientHandler() throws Exception {
        String clientInput = "MOVE A3-B4\nMOVE Z9-A1\nMOVE B4-C5\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(clientInput.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        when(socket.getInputStream()).thenReturn(inputStream);
        when(socket.getOutputStream()).thenReturn(outputStream);

        ClientHandler handler = new ClientHandler(socket, gameServer, PieceColor.WHITE);
        handler.run();

        verify(gameServer, times(2)).handlePlayerMove(eq(handler), any(Move.class));

        String serverResponse = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(serverResponse.contains(Protocol.PREFIX_ERROR));
    }
}