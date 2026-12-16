package checkers.network;

import checkers.ui.ConsoleUI;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class GameClient {

    private final String host;
    private final int port;
    private final ConsoleUI ui;
    private volatile boolean running;

    public GameClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.ui = new ConsoleUI();
    }

    public void start() {
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            running = true;
            ui.showMessage("Polaczono z serwerem " + host + ":" + port);

            Thread listenerThread = new Thread(() -> listenToServer(in));
            listenerThread.setDaemon(true);
            listenerThread.start();

            while (running && scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }
                if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                    running = false;
                    break;
                }
                if (!isValidMoveSyntax(input)) {
                    ui.showMessage("Niepoprawny format ruchu. Wpisz ruch w formacie np. A3-B4.");
                    continue;
                }
                out.println("MOVE " + input);
            }
        } catch (IOException e) {
            ui.showMessage("Blad polaczenia z serwerem: " + e.getMessage());
        } finally {
            running = false;
        }
    }

    private void listenToServer(BufferedReader in) {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                handleServerMessage(line);
            }
        } catch (IOException e) {
            if (running) {
                ui.showMessage("Utracono polaczenie z serwerem.");
            }
        } finally {
            running = false;
        }
    }

    private void handleServerMessage(String line) {
        if (line.startsWith(Protocol.PREFIX_BOARD)) {
            String boardData = line.substring(Protocol.PREFIX_BOARD.length()).trim();
            boardData = boardData.replace("\\n", "\n");
            ui.renderBoard(boardData);
            return;
        }

        if (line.startsWith(Protocol.PREFIX_WIN)) {
            ui.showMessage(formatMessage(line));
            running = false;
            return;
        }

        ui.showMessage(formatMessage(line));
    }

    private String formatMessage(String line) {
        if (line.startsWith(Protocol.PREFIX_INFO)) {
            return line.substring(Protocol.PREFIX_INFO.length()).trim();
        }
        if (line.startsWith(Protocol.PREFIX_TURN)) {
            return "Tura: " + line.substring(Protocol.PREFIX_TURN.length()).trim();
        }
        if (line.startsWith(Protocol.PREFIX_COLOR)) {
            return "Twoj kolor: " + line.substring(Protocol.PREFIX_COLOR.length()).trim();
        }
        if (line.startsWith(Protocol.PREFIX_ERROR)) {
            return "Blad: " + line.substring(Protocol.PREFIX_ERROR.length()).trim();
        }
        if (line.startsWith(Protocol.PREFIX_WIN)) {
            return "Koniec gry! " + line.substring(Protocol.PREFIX_WIN.length()).trim();
        }
        return line;
    }

    private boolean isValidMoveSyntax(String input) {
        try {
            return MoveParser.parse(input) != null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;

        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                host = args[0];
                if (args.length >= 2) {
                    port = Integer.parseInt(args[1]);
                }
            }
        }

        GameClient client = new GameClient(host, port);
        client.start();
    }
}