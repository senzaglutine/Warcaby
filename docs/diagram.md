```mermaid
classDiagram
    direction TB

    namespace checkers_model {
        class PieceColor {
            <<enumeration>>
            WHITE
            BLACK
        }

        class Piece {
            -PieceColor color
        }

        class Field {
            -int row
            -int col
            -boolean dark
            -Piece piece
            +isEmpty() boolean
        }

        class Board {
            -Field[][] fields
            +getField(row, col) Field
            +isInsideBoard(row, col) boolean
            +countPieces(color) int
            +serialize() String
        }

        class Move {
            -int fromRow, fromCol
            -int toRow, toCol
        }

        class MoveResult {
            -boolean valid
            -String message
            +ok(msg) MoveResult$
            +error(msg) MoveResult$
            +isValid() boolean
        }
    }

    namespace checkers_logic {
        class GameEngine {
            <<interface>>
            +makeMove(player, move) MoveResult
            +getBoardState() String
            +getCurrentTurn() PieceColor
            +isGameOver() boolean
            +getWinner() PieceColor
        }

        class MoveValidator {
            <<interface>>
            +validateAndExecute(board, player, move) MoveResult
        }

        class BasicMoveValidator {
            <<Strategy>>
            +validateAndExecute(board, player, move) MoveResult
        }

        class BoardFactory {
            <<Factory Method>>
            +createInitialBoard() Board$
        }

        class GameSession {
            <<Facade>>
            -PieceColor currentTurn
            -boolean gameOver
            -PieceColor winner
            +makeMove(player, move) MoveResult
            +getBoardState() String
            +getCurrentTurn() PieceColor
            +isGameOver() boolean
            +getWinner() PieceColor
        }
    }

    namespace checkers_network {
        class ServerApp {
            +main(args) void$
        }

        class GameServer {
            -int port
            +start() void
            +handlePlayerMove(sender, move) void
            +stop() void
        }

        class ClientHandler {
            <<Runnable / Observer>>
            -PieceColor color
            +run() void
            +sendMessage(msg) void
            +close() void
        }

        class GameClient {
            <<MVC Controller>>
            -String host
            -int port
            +start() void
            +main(args) void$
        }

        class MoveParser {
            +parse(text) Move$
            +format(move) String$
        }

        class Protocol {
            <<constants>>
            PREFIX_MOVE, PREFIX_BOARD, PREFIX_TURN
            PREFIX_COLOR, PREFIX_INFO, PREFIX_ERROR, PREFIX_WIN
        }
    }

    namespace checkers_ui {
        class ConsoleUI {
            <<MVC View>>
            +renderBoard(serializedBoard) void
            +showMessage(message) void
        }
    }

    %% Model
    Board "1" *-- "64" Field
    Field "1" o-- "0..1" Piece
    Piece --> "1" PieceColor

    %% Logika
    GameSession ..|> GameEngine
    BasicMoveValidator ..|> MoveValidator
    GameSession "1" o-- "1" Board
    GameSession "1" o-- "1" MoveValidator
    GameSession ..> BoardFactory
    BoardFactory ..> Board
    MoveValidator ..> Board

    %% Siec i UI
    ServerApp ..> GameSession
    ServerApp ..> GameServer
    GameServer "1" --> "1" GameEngine
    GameServer "1" *-- "0..2" ClientHandler
    GameServer ..> Protocol
    ClientHandler "1" --> "1" GameServer
    ClientHandler ..> MoveParser
    ClientHandler ..> Protocol
    GameClient "1" *-- "1" ConsoleUI
    GameClient ..> MoveParser
    GameClient ..> Protocol
    GameClient ..> GameServer : TCP
```