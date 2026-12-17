# Warcaby – Iteracja 1

Sieciowa gra w warcaby klasyczne na planszy 8×8 w architekturze klient–serwer (Java 17, Maven). W Iteracji 1 zaimplementowano interfejs konsolowy oraz zasady 1–4.

## Zakres funkcjonalny (Iteracja 1)

- Plansza 8×8 (do gry wykorzystywane są 32 ciemne pola).
- Rozstawienie początkowe: po 12 pionów białych (`w`) i czarnych (`b`) w trzech pierwszych rzędach po obu stronach planszy.
- Rozgrywka dla dwóch graczy przez gniazda TCP; weryfikacja ruchów odbywa się wyłącznie po stronie serwera.
- Zaczynają białe, tury wykonywane są naprzemiennie.
- Zwykły ruch piona o 1 pole po przekątnej do przodu oraz pojedyncze bicie o 2 pola po przekątnej (do przodu i do tyłu).
- Zakończenie partii po zbiciu wszystkich pionów jednego z graczy.
- Brak przymusu bicia, bicia wielokrotnego oraz promocji na damkę (poza zakresem Iteracji 1).

## Architektura i pakiety

- `checkers.model` (`PieceColor`, `Piece`, `Field`, `Board`, `Move`, `MoveResult`) – model danych reprezentujący planszę, piony, ruch i wynik walidacji.
- `checkers.logic` (`GameEngine`, `BoardFactory`, `MoveValidator`, `BasicMoveValidator`, `GameSession`) – logika gry i walidacja ruchów, oddzielone od sieci i UI.
- `checkers.network` (`Protocol`, `MoveParser`, `GameServer`, `ClientHandler`, `GameClient`, `ServerApp`) – komunikacja TCP, protokół tekstowy, obsługa klientów oraz klasy startowe.
- `checkers.ui` (`ConsoleUI`) – wypisywanie planszy i komunikatów w konsoli.

### Zastosowane wzorce i zasady projektowe

- **Strategy** (`MoveValidator`, `BasicMoveValidator`) – wydzielenie reguł walidacji ruchów pod rozbudowę w kolejnych iteracjach.
- **Facade** (`GameSession` implementujący `GameEngine`) – pojedynczy, synchronizowany punkt wejścia do logiki gry dla serwera.
- **Factory Method** (`BoardFactory.createInitialBoard()`, `MoveResult.ok()` / `MoveResult.error()`) – tworzenie planszy początkowej oraz obiektów wyniku ruchu.
- **Observer / Listener** (`GameServer`, `ClientHandler`) – wątki nasłuchujące zdarzeń od obu graczy i rozsyłające stan planszy, turę oraz wynik partii.
- **MVC** – oddzielenie stanu i logiki (`checkers.model`, `checkers.logic`), widoku (`ConsoleUI`) i kontrolera klienta (`GameClient`).
- **GRASP / SOLID (Low Coupling, Indirection, SRP)** – `GameServer` zależy wyłącznie od interfejsu `GameEngine`, a parsowanie, protokół, renderowanie i walidacja znajdują się w osobnych klasach.

## Wymagania

- JDK 17 (lub nowszy)
- Apache Maven

## Kompilacja, testy i Checkstyle

Uruchomienie testów jednostkowych (JUnit 5 + Mockito):

```bash
mvn clean test
```

## Uruchomienie gry dla dwóch graczy

Projekt ma dwie klasy startowe (`ServerApp` i `GameClient`), dlatego uruchamia się go przez `java -cp ...`, a nie `java -jar`. Wszystkie poniższe polecenia wykonuj w katalogu głównym repozytorium.

### Wariant 1: Na jednym komputerze (3 terminale, z pliku JAR)

Najpierw zbuduj projekt:

```bash
mvn package
```

Następnie otwórz trzy osobne terminale:

1. **Terminal 1 – serwer** (domyślny port `5000`):

   ```bash
   java -cp target/checkers-1.0-SNAPSHOT.jar checkers.network.ServerApp
   ```

2. **Terminal 2 – Gracz 1 (`WHITE`)**:

   ```bash
   java -cp target/checkers-1.0-SNAPSHOT.jar checkers.network.GameClient
   ```

3. **Terminal 3 – Gracz 2 (`BLACK`)**:

   ```bash
   java -cp target/checkers-1.0-SNAPSHOT.jar checkers.network.GameClient
   ```

> Pierwszy połączony klient otrzymuje kolor `WHITE`, drugi `BLACK`. Plansza oraz informacja o pierwszej turze pojawią się u obu graczy dopiero po dołączeniu drugiego klienta.

## Sterowanie i przykładowe ruchy

- Ruchy wpisuje się w formacie `A3-B4` (wielkość liter nie ma znaczenia; kolumny `A–H`, wiersze `1–8`).
- Przykładowy start rozgrywki:
  - Gracz 1 (`WHITE`): `A3-B4`
  - Gracz 2 (`BLACK`): `B6-A5`
- Wyjście z klienta: `exit` lub `quit`.
- Oznaczenia na planszy: `w` – biały pion, `b` – czarny pion, `.` – puste pole.
