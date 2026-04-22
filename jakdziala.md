# Jak działa program - Symulacja Skrzyżowania

## Spis treści

1. [Architektura aplikacji](#1-architektura-aplikacji)
2. [Struktura projektu](#2-struktura-projektu)
3. [Model danych](#3-model-danych)
4. [Serwis symulacji](#4-serwis-symulacji)
5. [REST API](#5-rest-api)
6. [Przepływ danych](#6-przepływ-danych)
7. [Przykłady użycia](#7-przykłady-użycia)

---

## 1. Architektura aplikacji

Aplikacja jest zbudowana w oparciu o **Spring Boot** i realizuje symulację skrzyżowania drogowego z czterema drogami (NORTH, SOUTH, EAST, WEST).

### Warstwy architektury:

```
┌─────────────────────────────────────────┐
│  REST Controller (HTTP)                 │  <- Warstwa prezentacji
│  - SimulationController               │
├─────────────────────────────────────────┤
│  Service (logika biznesowa)             │  <- Warstwa logiki
│  - IntersectionService                │
├─────────────────────────────────────────┤
│  Model/DTO (dane)                       │  <- Warstwa danych
│  - Road, Vehicle, TrafficLight          │
│  - Command, StepStatus, SimulationResult│
└─────────────────────────────────────────┘
```

---

## 2. Struktura projektu

```
src/main/java/org/example/
├── Application.java              # Główna klasa Spring Boot
├── TrafficLight.java            # Enum: RED, GREEN
├── Vehicle.java                 # Record: dane pojazdu
├── Road.java                    # Droga z kolejką pojazdów
├── controller/
│   └── SimulationController.java # REST endpointy
├── service/
│   └── IntersectionService.java  # Logika symulacji
└── dto/
    ├── Command.java              # Komenda (addVehicle/step)
    ├── CommandList.java           # Lista komend
    ├── StepStatus.java           # Status jednego kroku
    └── SimulationResult.java    # Wynik symulacji
```

---

## 3. Model danych

### 3.1 TrafficLight (sygnalizacja)

```java
public enum TrafficLight {
    RED,    // Zakaz ruchu
    GREEN   // Dozwolony przejazd
}
```

**Zadanie:** Reprezentuje stany świateł na każdej drodze skrzyżowania.

---

### 3.2 Vehicle (pojazd)

```java
public record Vehicle(String vehicleId, String startRoad, String endRoad) {}
```

**Pola:**
- `vehicleId` - unikalny identyfikator pojazdu (np. "V1")
- `startRoad` - droga wjazdu (NORTH, SOUTH, EAST, WEST)
- `endRoad` - droga wyjazdu (NORTH, SOUTH, EAST, WEST)

**Zadanie:** Reprezentuje pojazd chcący przejechać przez skrzyżowanie.

**Dlaczego record?** To immutable (niezmienny) obiekt danych - idealny dla DTO.

---

### 3.3 Road (droga)

```java
public class Road {
    private final String name;                // Nazwa drogi
    private final List<Lane> lanes;           // Lista pasów (lewo, prosto, prosto+prawo)
    private TrafficLight currentLight;     // Stan światła
}
```

**Metody:**
- `addVehicle(Vehicle)` - dodaje pojazd do odpowiedniego pasa na podstawie kierunku
- `getLanes()` - zwraca listę pasów
- `setLight(TrafficLight)` - ustawia stan światła na drodze i wszystkich pasach
- `getLight()` - zwraca stan światła
- `hasVehicles()` - sprawdza czy są pojazdy na jakimkolwiek pasie
- `getQueueSize()` - zwraca sumaryczną liczbę pojazdów ze wszystkich pasów

**Zadanie:** Reprezentuje jedną drogę skrzyżowania, zarządza pasami ruchu i światłem. Wybiera odpowiedni pas dla wjeżdżającego pojazdu.

---

### 3.4 DTOs (Data Transfer Objects)

Służą do przesyłania danych przez HTTP.

**Command.java** - pojedyncza komenda:
```java
{
    "type": "addVehicle" | "step",
    "vehicleId": "V1",      // opcjonalne
    "startRoad": "NORTH",   // opcjonalne
    "endRoad": "EAST"      // opcjonalne
}
```

**StepStatus.java** - status kroku:
```java
{
    "leftVehicles": [Vehicle, Vehicle, ...]  // pojazdy które opuściły skrzyżowanie
}
```

**SimulationResult.java** - wynik symulacji:
```java
{
    "stepStatuses": [StepStatus, StepStatus, ...]  // wszystkie kroki
}
```

---

## 4. Serwis symulacji

### 4.1 IntersectionService

To serce aplikacji - zarządza całą symulacją.

**Pola:**
```java
private final Map<String, Road> roads;      // 4 drogi skrzyżowania
private final Set<String> greenDirections;  // Kierunki z zielonym światłem
private int greenDuration;                 // Ile kroków zostało fazy zielonej
private int currentPhaseDuration;           // Czas trwania bieżącej fazy
```

**Inicjalizacja:**
```java
public IntersectionService() {
    // Tworzy 4 drogi
    roads.put("NORTH", new Road("NORTH"));
    roads.put("SOUTH", new Road("SOUTH"));
    roads.put("EAST", new Road("EAST"));
    roads.put("WEST", new Road("WEST"));

    // Ustawia początkową fazę zieloną (NORTH-SOUTH)
    setGreenPhase("NORTH", "SOUTH");
    greenDuration = 1;
}
```

---

### 4.2 Dodawanie pojazdów

```java
public void addVehicle(String vehicleId, String startRoad, String endRoad) {
    Road road = roads.get(startRoad);  // Pobiera drogę
    if (road != null) {
        road.addVehicle(new Vehicle(vehicleId, startRoad, endRoad));
    }
}
```

**Krok po kroku:**
1. Znajdź drogę po nazwie (np. "NORTH")
2. Utwórz nowy obiekt Vehicle
3. Dodaj pojazd do kolejki na tej drodze

---

### 4.3 Wykonanie kroku (step)

To najważniejsza metoda - realizuje jeden krok symulacji.

```java
public StepStatus step() {
    // KROK 1: Sprawdź czy trzeba przełączyć światła
    if (greenDuration == 0) {
        switchToNextPhase();
    }

    // KROK 2: Usuń pojazdy z zielonych dróg (po jednym z każdego pasa)
    List<Vehicle> leftVehicles = new ArrayList<>();
    for (String dir : greenDirections) {
        Road road = roads.get(dir);
        for (Lane lane : road.getLanes()) {
            if (lane.hasVehicle()) {
                leftVehicles.add(lane.removeVehicle());
            }
        }
    }

    // KROK 3: Zmniejsz czas fazy
    if (greenDuration > 0) {
        greenDuration--;
        currentPhaseDuration++;
    }

    // KROK 4: Zwróć status
    return new StepStatus(leftVehicles);
}
```

**Krok po kroku:**

| Krok | Opis |
|------|------|
| 1 | Jeśli `greenDuration == 0`, przełącz światła na następną fazę |
| 2 | Dla każdej drogi z zielonym światłem, usuń pierwszy pojazd |
| 3 | Zmniejsz licznik fazy zielonej |
| 4 | Zwróć listę pojazdów które opuściły skrzyżowanie |

---

### 4.4 Przełączanie fazy (switchToNextPhase)

Logika decydująca o tym, które światła zapalić:

```java
private void switchToNextPhase() {
    String[] ns = {"NORTH", "SOUTH"};
    String[] ew = {"EAST", "WEST"};

    // Policz pojazdy na każdej stronie
    int nsQueueSize = getTotalQueueSize(ns);  // Północ-Południe
    int ewQueueSize = getTotalQueueSize(ew);  // Wschód-Zachód

    // Decyzja:
    if (nsQueueSize == 0 && ewQueueSize > 0) {
        setGreenPhase(ew);                    // Tylko E-W ma pojazdy
    } else if (ewQueueSize == 0 && nsQueueSize > 0) {
        setGreenPhase(ns);                    // Tylko N-S ma pojazdy
    } else if (nsQueueSize > 0 && ewQueueSize > 0) {
        // Obie strony mają pojazdy - przełącz na przeciwną
        setGreenPhase(isNsGreen ? ew : ns);
    } else if (nsQueueSize > 0) {
        setGreenPhase(ns);
    } else if (ewQueueSize > 0) {
        setGreenPhase(ew);
    }

    greenDuration = 1;
}
```

**Zasada działania:**
- Zawsze jedna para przeciwległych dróg ma zielone (N-S lub E-W)
- Jeśli jedna strona nie ma pojazdów, a druga ma - przełącz na tę drugą
- Jeśli obie mają pojazdy - przełącz na przeciwną niż aktualnie

---

### 4.5 Ustawianie fazy zielonej

```java
private void setGreenPhase(String... directions) {
    greenDirections.clear();

    // Ustaw zielone dla podanych kierunków
    for (String dir : directions) {
        greenDirections.add(dir);
        roads.get(dir).setLight(TrafficLight.GREEN);
    }

    // Ustaw czerwone dla pozostałych
    String[] all = {"NORTH", "SOUTH", "EAST", "WEST"};
    for (String dir : all) {
        if (!greenDirections.contains(dir)) {
            roads.get(dir).setLight(TrafficLight.RED);
        }
    }
}
```

---

## 5. REST API

Aplikacja udostępnia 4 endpointy:

### 5.1 POST /api/simulation/vehicle
Dodaje pojazd do kolejki.

**Request:**
```json
{
    "type": "addVehicle",
    "vehicleId": "V1",
    "startRoad": "NORTH",
    "endRoad": "EAST"
}
```

**Response:** `200 OK` (puste ciało)

---

### 5.2 POST /api/simulation/step
Wykonuje jeden krok symulacji.

**Response:**
```json
{
    "leftVehicles": [
        {"vehicleId": "V1", "startRoad": "NORTH", "endRoad": "EAST"}
    ]
}
```

---

### 5.3 GET /api/simulation/status
Zwraca status kolejek.

**Response:**
```json
{
    "NORTH": 2,
    "SOUTH": 0,
    "EAST": 1,
    "WEST": 3
}
```

---

### 5.4 POST /api/simulation/run
Uruchamia pełną symulację z listy komend.

**Request:**
```json
{
    "commands": [
        {"type": "addVehicle", "vehicleId": "V1", "startRoad": "NORTH", "endRoad": "EAST"},
        {"type": "addVehicle", "vehicleId": "V2", "startRoad": "SOUTH", "endRoad": "WEST"},
        {"type": "step"},
        {"type": "step"}
    ]
}
```

**Response:**
```json
{
    "stepStatuses": [
        {"leftVehicles": [{"vehicleId": "V1", ...}]},
        {"leftVehicles": [{"vehicleId": "V2", ...}]}
    ]
}
```

---

## 6. Przepływ danych

### Scenariusz: Uruchomienie symulacji przez API

```
1. Klient wysyła POST /api/simulation/run
         │
         ▼
2. Spring deserializuje JSON na CommandList
         │
         ▼
3. SimulationController.runSimulation()
         │
         ▼
4. IntersectionService.runSimulation(commands)
         │
         ├──► Dla każdej komendy "addVehicle":
         │       addVehicle() → dodaj do kolejki Road
         │
         └──► Dla każdej komendy "step":
                 step() → przełącz światła jeśli trzeba
                        → usuń pojazdy z zielonych dróg
                        → zwróć StepStatus
         │
         ▼
5. SimulationResult (lista StepStatus)
         │
         ▼
6. Spring serializuje na JSON i zwraca klientowi
```

---

## 7. Przykłady użycia

### Przykład 1: Prosta symulacja

Dodaj 2 pojazdy z NORTH, wykonaj 2 kroki:

```
Inicjalizacja:
- NORTH: RED, SOUTH: GREEN (początkowa faza)
- Kolejka NORTH: [V1, V2]

Krok 1: step()
- SOUTH ma GREEN z poprzedniej fazy
- GREEN trwa jeszcze 1 krok
- Usuwam pojazdy z SOUTH (puste)

Krok 2: step()
- GREEN się skończyło (greenDuration == 0)
- Przełącz na NORTH (bo SOUTH puste)
- Usuwam V1 z NORTH
- Wynik: leftVehicles = [V1]
```

### Przykład 2: Pełna symulacja przez API

```bash
# Dodaj pojazdy
curl -X POST http://localhost:8080/api/simulation/vehicle \
  -H "Content-Type: application/json" \
  -d '{"type":"addVehicle","vehicleId":"V1","startRoad":"NORTH","endRoad":"EAST"}'

# Wykonaj krok
curl -X POST http://localhost:8080/api/simulation/step

# Sprawdź status
curl http://localhost:8080/api/simulation/status
```

### Przykład 3: Batch symulacja

```bash
curl -X POST http://localhost:8080/api/simulation/run \
  -H "Content-Type: application/json" \
  -d '{
    "commands": [
      {"type":"addVehicle","vehicleId":"V1","startRoad":"NORTH","endRoad":"EAST"},
      {"type":"addVehicle","vehicleId":"V2","startRoad":"SOUTH","endRoad":"WEST"},
      {"type":"step"},
      {"type":"step"}
    ]
  }'
```

---

## Podsumowanie

| Komponent | Odpowiedzialność |
|----------|-----------------|
| `Road` | Kolejka pojazdów + światło na jednej drodze |
| `Vehicle` | Dane pojazdu (id, start, end) |
| `TrafficLight` | Stany świateł (RED, GREEN) |
| `IntersectionService` | Logika symulacji (kolejki, światła, kroki) |
| `SimulationController` | REST API |
| DTOs | Transfer danych przez HTTP |

Program realizuje symulację skrzyżowania zgodnie z zasadami OOP i KISS - każdy komponent ma jedną, jasno określoną odpowiedzialność.