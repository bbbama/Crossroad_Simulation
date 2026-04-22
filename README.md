# Symulacja Inteligentnych Świateł Drogowych

Projekt realizuje symulację inteligentnego skrzyżowania czterostronnego (NORTH, SOUTH, EAST, WEST). System automatycznie zarządza cyklami świateł, analizując natężenie ruchu na poszczególnych pasach, aby zminimalizować czas oczekiwania kierowców.

## 🚀 Jak uruchomić program

Program można uruchomić za pomocą jednej komendy z poziomu terminala, podając plik z komendami wejściowymi oraz nazwę pliku wynikowego.

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="input.json output.json"
```

*   `input.json` – plik zawierający listę komend (pojazdy i kroki symulacji).
*   `output.json` – plik, w którym zostanie zapisany wynik symulacji.

---

## 🚦 Logika działania systemu

### 1. Budowa skrzyżowania
Skrzyżowanie składa się z 4 dróg dojazdowych. Każda droga posiada **3 niezależne pasy ruchu**:
*   **Lewy:** dla skręcających w lewo.
*   **Środkowy:** dla jadących prosto.
*   **Prawy:** dla jadących prosto lub skręcających w prawo.

Dzięki temu w jednym kroku (na zielonym świetle) z jednej drogi mogą wyjechać nawet **3 pojazdy jednocześnie** (po jednym z każdego pasa).

### 2. Cykle świateł (Fazy)
System pracuje w cyklu 4-fazowym, co zapewnia bezpieczeństwo i brak kolizji:
1.  **NS_GREEN:** Zielone dla Północy i Południa.
2.  **NS_YELLOW:** Żółte dla Północy i Południa (przygotowanie do zmiany).
3.  **EW_GREEN:** Zielone dla Wschodu i Zachodu.
4.  **EW_YELLOW:** Żółte dla Wschodu i Zachodu.

### 3. Inteligentny Algorytm (Smart Switching)
To "mózg" systemu. Zamiast sztywnego przełączania czasu, algorytm analizuje sytuację w każdym kroku:
*   **Wykrywanie pustych dróg:** Jeśli na drodze z zielonym światłem nie ma już aut, a na innych drogach ktoś czeka – system natychmiast zmienia fazę na żółtą, by nie marnować czasu.
*   **Obsługa korków:** Jeśli na czerwonym świetle utworzy się korek (powyżej 5 aut), a na drodze z zielonym ruchem jest małe natężenie, system wcześniej kończy fazę zieloną, by rozładować zator.
*   **Dynamiczna faza:** System potrafi przeskoczyć fazę zieloną dla kierunku, na którym nikt nie stoi.

---

## 📋 Format danych JSON

### Wejście (input.json)
Program przyjmuje listę komend: `addVehicle` (dodanie auta) oraz `step` (wykonanie kroku czasu).
```json
{
  "commands": [
    { "type": "addVehicle", "vehicleId": "v1", "startRoad": "south", "endRoad": "north" },
    { "type": "step" }
  ]
}
```

### Wyjście (output.json)
Zwraca listę identyfikatorów pojazdów, które opuściły skrzyżowanie w każdym kroku.
```json
{
  "stepStatuses": [
    { "leftVehicles": ["v1"] }
  ]
}
```

---

## 🛠 Technologie
*   **Java 17+**
*   **Spring Boot** (zarządzanie komponentami i obsługa JSON)
*   **Jackson** (biblioteka do plików JSON)
*   **JUnit 5** (testy automatyczne)

---
*Autor: Bartek*
