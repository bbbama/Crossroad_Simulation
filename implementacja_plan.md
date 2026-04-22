# Plan Implementacji Symulacji Inteligentnych Świateł Drogowych

Ten dokument opisuje krok po kroku, jak zaimplementować symulację skrzyżowania w języku Java, zgodnie z wymaganiami zadania.

## Krok 1: Przygotowanie struktury projektu
1.  **Modelowanie danych (Klasy POJO/Records):**
    *   `Vehicle`: klasa przechowująca `id`, `startRoad` i `endRoad`.
    *   `Intersection`: główna klasa zarządzająca stanem skrzyżowania.
    *   `Road`: reprezentacja drogi (kolejka pojazdów, nazwa kierunku).
    *   `TrafficLight`: reprezentacja sygnalizatora (kolor: RED, YELLOW, GREEN).
2.  **Obsługa JSON (Biblioteka Jackson lub Gson):**
    *   Dodanie zależności do `pom.xml` (jeśli używasz Mavena).
    *   Stworzenie klas do mapowania wejściowego JSON (`Command`, `CommandList`) i wyjściowego (`StepStatus`, `SimulationResult`).

## Krok 2: Implementacja logiki skrzyżowania
1.  **Zarządzanie kolejkami:** Każda z czterech dróg (N, S, E, W) powinna posiadać własną kolejkę (np. `LinkedList` lub `ArrayDeque`), do której trafiają pojazdy.
2.  **Logika świateł:**
    *   Zdefiniuj dozwolone fazy (np. faza pionowa: N-S zielone, E-W czerwone; faza pozioma: E-W zielone, N-S czerwone).
    *   Zapewnij mechanizm bezpieczeństwa: nigdy nie pozwól na zielone światło dla kolidujących kierunków jednocześnie.
3.  **Algorytm "Inteligentny":**
    *   Zaimplementuj prosty licznik pojazdów na każdej drodze.
    *   Decyduj o zmianie świateł na podstawie tego, gdzie kolejka jest najdłuższa lub kto czeka najdłużej.

## Krok 3: Obsługa komend i pętla symulacji
1.  **Parser JSON:** Napisz klasę, która wczyta plik wejściowy i zamieni go na listę obiektów `Command`.
2.  **Obsługa `addVehicle`:** Metoda dodająca nowy obiekt `Vehicle` do odpowiedniej kolejki na podstawie `startRoad`.
3.  **Obsługa `step`:**
    *   Sprawdzenie aktualnego stanu świateł.
    *   Usunięcie pojazdów z początku kolejki drogi, która ma zielone światło (np. jeden pojazd na krok).
    *   Zapisanie ID tych pojazdów do listy `leftVehicles` dla bieżącego kroku.
    *   Aktualizacja stanów świateł (jeśli algorytm tego wymaga w danym kroku).

## Krok 4: Wejście i wyjście (CLI)
1.  **Interfejs wiersza poleceń:** W klasie `Main` obsłuż parametry `args[0]` (ścieżka do pliku wejściowego) i `args[1]` (ścieżka do pliku wyjściowego).
2.  **Zapis wyników:** Po przetworzeniu wszystkich komend, zserializuj obiekt wyników do JSON i zapisz go w wyznaczonym pliku.

## Krok 5: Testowanie i Walidacja
1.  **Testy jednostkowe:** Stwórz testy sprawdzające, czy pojazdy nie przejeżdżają na czerwonym świetle.
2.  **Testy integracyjne:** Uruchom symulację na przykładowym pliku JSON z polecenia i porównaj wynik.

## Krok 6: Rozszerzenia (Bonusy)
*   **Żółte światło:** Dodaj fazę przejściową między zielonym a czerwonym.
*   **Wiele pasów:** Rozdziel drogi na pasy do jazdy prosto i do skrętu.
*   **GUI:** Prosta wizualizacja w JavaFX lub Swing (opcjonalnie, jeśli chcesz zabłysnąć).
*   **Readme:** Opisz jak działa Twój algorytm sterowania światłami.

---
**Sugestia:** Zacznij od Kroku 1 i 2, tworząc prosty model skrzyżowania, a potem przejdź do obsługi JSON.
