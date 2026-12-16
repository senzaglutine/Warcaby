package checkers.network;

import checkers.logic.GameEngine;
import checkers.model.Move;
import checkers.model.MoveResult;
import checkers.model.PieceColor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {
    private final int port;
    private final GameEngine gameEngine;
    private ServerSocket serverSocket;
    private ClientHandler whitePlayer;
    private ClientHandler blackPlayer;

    public GameServer(int port, GameEngine gameEngine) {
        this.port = port;
        this.gameEngine = gameEngine;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);

            Socket whiteSocket = serverSocket.accept();
            whitePlayer = new ClientHandler(whiteSocket, this, PieceColor.WHITE);
            whitePlayer.sendMessage(Protocol.PREFIX_COLOR + " " + PieceColor.WHITE);

            Socket blackSocket = serverSocket.accept();
            blackPlayer = new ClientHandler(blackSocket, this, PieceColor.BLACK);
            blackPlayer.sendMessage(Protocol.PREFIX_COLOR + " " + PieceColor.BLACK);

            new Thread(whitePlayer).start();
            new Thread(blackPlayer).start();

            broadcast(Protocol.PREFIX_BOARD + " " + gameEngine.getBoardState());
            broadcast(Protocol.PREFIX_TURN + " " + gameEngine.getCurrentTurn());
        } catch (IOException e) {
            System.err.println("Błąd serwera: " + e.getMessage());
            stop();
        }
    }

    public synchronized void handlePlayerMove(ClientHandler sender, Move move) {
        PieceColor playerColor = sender.getColor();
        MoveResult result = gameEngine.makeMove(playerColor, move);

        if (!result.isValid()) {
            sender.sendMessage(Protocol.PREFIX_ERROR + " " + result.getMessage());
            return;
        }

        broadcast(Protocol.PREFIX_BOARD + " " + gameEngine.getBoardState());
        broadcast(Protocol.PREFIX_TURN + " " + gameEngine.getCurrentTurn());

        if (gameEngine.isGameOver()) {
            broadcast(Protocol.PREFIX_WIN + " " + gameEngine.getWinner());
        }
    }

    private void broadcast(String msg) {
        if (whitePlayer != null) {
            whitePlayer.sendMessage(msg);
        }
        if (blackPlayer != null) {
            blackPlayer.sendMessage(msg);
        }
    }

    public void stop() {
        if (whitePlayer != null) {
            whitePlayer.close();
        }
        if (blackPlayer != null) {
            blackPlayer.close();
        }
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Błąd podczas zamykania serwera: " + e.getMessage());
        }
    }
}