package checkers.network;

import checkers.model.Move;
import checkers.model.PieceColor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameServer server;
    private final PieceColor color;
    private final BufferedReader input;
    private final PrintWriter output;

    public ClientHandler(Socket socket, GameServer server, PieceColor color) throws IOException {
        this.socket = socket;
        this.server = server;
        this.color = color;
        this.input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.output = new PrintWriter(socket.getOutputStream(), true);
    }

    public PieceColor getColor() {
        return color;
    }

    public void sendMessage(String msg) {
        if (output != null) {
            output.println(msg);
        }
    }

    public void close() {
        try {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Błąd podczas zamykania połączenia klienta: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = input.readLine()) != null) {
                if (line.startsWith(Protocol.PREFIX_MOVE)) {
                    try {
                        String rawMove = line.substring(Protocol.PREFIX_MOVE.length()).trim();
                        Move move = MoveParser.parse(rawMove);
                        server.handlePlayerMove(this, move);
                    } catch (IllegalArgumentException e) {
                        sendMessage(Protocol.PREFIX_ERROR + " " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Utracono połączenie z graczem " + color + ": " + e.getMessage());
        } finally {
            close();
        }
    }
}