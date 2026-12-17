package checkers.network;

import checkers.logic.GameEngine;
import checkers.logic.GameSession;

public class ServerApp {

    public static void main(String[] args) {
        int port = 5000;

        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Nieprawidłowy numer portu, uruchamiam na domyślnym: " + port);
            }
        }

        GameEngine engine = new GameSession();
        GameServer server = new GameServer(port, engine);

        try {
            System.out.println("Start serwera warcabów na porcie " + port + "...");
            server.start();
        } catch (Exception e) {
            System.err.println("Błąd serwera: " + e.getMessage());
        }
    }
}