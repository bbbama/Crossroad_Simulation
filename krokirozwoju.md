# Krok po kroku: Rozwój symulacji skrzyżowania

## Spis treści

1. [Faza 1: Dodanie żółtego światła](#faza-1-dodanie-żółtego-światła)
2. [Faza 2: Wiele pasów ruchu na drodze](#faza-2-wiele-pasów-ruchu-na-drodze)
3. [Faza 3: Strzałka w prawo](#faza-3-strzałka-w-prawo)

---

## Faza 1: Dodanie żółtego światła

### Cel
Dodanie fazy przejściowej między czerwonym a zielonym (i odwrotnie), aby symulacja była bardziej realistyczna.

### Krok 1: Rozszerzenie enuma TrafficLight

**Plik:** `src/main/java/org/example/TrafficLight.java`

```java
public enum TrafficLight {
    RED,        // Czerwone - zakaz ruchu
    YELLOW,     // Żółte - uwaga, zaraz zmieni się na czerwone/zielone
    GREEN       // Zielone - dozwolony przejazd
}
```

### Krok 2: Dodanie pola fazy w IntersectionService

**Plik:** `src/main/java/org/example/service/IntersectionService.java`

Dodaj nowe pole:

```java
/** Aktualny typ fazy sygnalizacji */
private SignalPhase currentPhase = SignalPhase.NS_GREEN;  // NS = North-South
```

Dodaj enum dla faz:

```java
private enum SignalPhase {
    NS_GREEN,   // Zielone dla North-South
    NS_YELLOW,  // Żółte dla North-South
    EW_GREEN,   // Zielone dla East-West
    EW_YELLOW   // Żółte dla East-West
}
```

### Krok 3: Modyfikacja metody step()

Zmień logikę tak, aby:
1. Z GREEN → po 1 kroku → YELLOW
2. Z YELLOW → po 1 kroku → GREEN na drugą stronę

```java
public StepStatus step() {
    // Obsłuż żółte światło
    if (currentPhase == SignalPhase.NS_YELLOW) {
        setPhase(SignalPhase.EW_GREEN);
    } else if (currentPhase == SignalPhase.EW_YELLOW) {
        setPhase(SignalPhase.NS_GREEN);
    }
    
    // Wykonaj standardowy krok (przepuść pojazdy jeśli GREEN lub YELLOW)
    // ...
}
```

### Krok 4: Aktualizacja Road

Upewnij się, że metoda `setLight()` obsługuje YELLOW.

---

## Faza 2: Wiele pasów ruchu na drodze

### Cel
Każda droga może mieć 2 lub więcej pasów (np. pas do skrętu, pas prosto).

### Krok 1: Utwórz klasę Lane (pas ruchu)

**Nowy plik:** `src/main/java/org/example/Lane.java`

```java
package org.example;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Reprezentuje jeden pas ruchu na drodze.
 */
public class Lane {
    /** Numer pasa (1, 2, ...) */
    private final int laneNumber;
    
    /** Typ pasa: STRAIGHT (prosto), RIGHT_TURN (skręt w prawo), LEFT_TURN (skręt w lewo) */
    private final LaneType type;
    
    /** Kolejka pojazdów na tym pasie */
    private final Queue<Vehicle> vehicles;
    
    /** Czy pas jest aktywny (ma zielone) */
    private boolean isGreen = false;
    
    public Lane(int laneNumber, LaneType type) {
        this.laneNumber = laneNumber;
        this.type = type;
        this.vehicles = new LinkedList<>();
    }
    
    public void addVehicle(Vehicle v) { vehicles.add(v); }
    public Vehicle removeFirst() { return vehicles.poll(); }
    public boolean hasVehicles() { return !vehicles.isEmpty(); }
    public int getQueueSize() { return vehicles.size(); }
    public void setGreen(boolean green) { this.isGreen = green; }
    public boolean isGreen() { return isGreen; }
    public LaneType getType() { return type; }
}

public enum LaneType {
    STRAIGHT,      // Jazda prosto
    RIGHT_TURN,   // Skręt w prawo
    LEFT_TURN     // Skręt w lewo
}
```

### Krok 2: Modyfikacja klasy Road

**Plik:** `src/main/java/org/example/Road.java`

```java
public class Road {
    private final String name;
    private final List<Lane> lanes = new ArrayList<>();
    private TrafficLight currentLight = TrafficLight.RED;
    
    public Road(String name, int laneCount) {
        this.name = name;
        // Domyślnie wszystkie pasy to STRAIGHT
        for (int i = 0; i < laneCount; i++) {
            lanes.add(new Lane(i + 1, LaneType.STRAIGHT));
        }
    }
    
    // Zwraca pierwszy pas z zielonym światłem który ma pojazdy
    public Lane getActiveLane() {
        for (Lane lane : lanes) {
            if (lane.isGreen() && lane.hasVehicles()) {
                return lane;
            }
        }
        return null;
    }
    
    // Ustaw zielone dla wszystkich pasów
    public void setGreenForAll(boolean green) {
        for (Lane lane : lanes) {
            lane.setGreen(green);
        }
    }
    
    // Dodaj pojazd do odpowiedniego pasa na podstawie endRoad
    public void addVehicle(Vehicle vehicle) {
        // Logika wyboru pasa: jeśli skręca w prawo, pas RIGHT_TURN
        LaneType desiredType = determineLaneType(vehicle.getStartRoad(), vehicle.getEndRoad());
        
        for (Lane lane : lanes) {
            if (lane.getType() == desiredType) {
                lane.addVehicle(vehicle);
                return;
            }
        }
        // Jeśli nie ma pasa do skrętu, dodaj do pierwszego pasa
        lanes.get(0).addVehicle(vehicle);
    }
    
    private LaneType determineLaneType(String start, String end) {
        // Logika: jeśli end jest "obok" start = skręt w prawo
        // N-S-E-W: North->East = prawo, East->South = prawo, itp.
        return LaneType.STRAIGHT; // Uproszczone
    }
}
```

### Krok 3: Aktualizacja IntersectionService

Zmień `getTotalQueueSize()` i `step()` aby iterować po pasach:

```java
// Zamiast
road.hasVehicles()

// Teraz
road.getActiveLane() != null
```

---

## Faza 3: Strzałka w prawo

### Cel
Dodanie dedykowanego zielonego światła ze strzałką do skrętu w prawo, które działa niezależnie od głównego zielonego.

### Krok 1: Rozszerzenie TrafficLight

```java
public enum TrafficLight {
    RED,
    YELLOW,
    GREEN,
    GREEN_ARROW_RIGHT  // Zielona strzałka w prawo
}
```

### Krok 2: Dodaj pole dla strzałki w Road

```java
public class Road {
    private TrafficLight mainLight = TrafficLight.RED;
    private TrafficLight rightArrowLight = TrafficLight.RED;
    
    // Strzałka w prawo może być zawsze aktywna gdy main jest RED
    // lub osobno kontrolowana
}
```

### Krok 3: Modyfikacja logiki w step()

```java
public StepStatus step() {
    List<Vehicle> leftVehicles = new ArrayList<>();
    
    // 1. Najpierw przepuść ze strzałki w prawo (jeśli aktywna)
    for (String dir : rightArrowDirections) {
        Road road = roads.get(dir);
        if (road.getRightArrowLight() == TrafficLight.GREEN_ARROW_RIGHT) {
            // Obsłuż pojazdy skręcające w prawo
        }
    }
    
    // 2. Potem główne zielone
    for (String dir : greenDirections) {
        Road road = roads.get(dir);
        if (road.getMainLight() == TrafficLight.GREEN) {
            // Obsłuż pojazdy jadące prosto
        }
    }
    
    return new StepStatus(leftVehicles);
}
```

### Krok 4: Dodaj endpoint do sterowania strzałką

```java
@PostMapping("/right-arrow/{road}/{enabled}")
public ResponseEntity<Void> setRightArrow(
    @PathVariable String road, 
    @PathVariable boolean enabled
) {
    intersectionService.setRightArrow(road, enabled);
    return ResponseEntity.ok();
}
```

---

## Podsumowanie zmian

| Faza | Nowe pliki | Modyfikowane pliki |
|------|------------|-------------------|
| 1. Żółte światło | - | `TrafficLight.java`, `IntersectionService.java` |
| 2. Wiele pasów | `Lane.java` | `Road.java`, `IntersectionService.java` |
| 3. Strzałka w prawo | - | `TrafficLight.java`, `Road.java`, `IntersectionService.java`, `SimulationController.java` |

---

## Sugestie dodatkowe

1. **Konfiguracja liczby pasów** - dodaj możliwość konfigurowania liczby pasów w `application.properties`
2. **Czas trwania żółtego** - dodaj parametr konfiguracyjny dla czasu trwania żółtego
3. **Statystyki** - zbieraj statystyki (np. ile pojazdów przejechało, średni czas oczekiwania)
4. **Wizualizacja** - dodaj prosty frontend do wizualizacji skrzyżowania

---

## Kolejność implementacji

Zalecana kolejność:

```
1. Żółte światło (najprostsze)
       ↓
2. Wiele pasów (wymaga przemyślenia modelu)
       ↓
3. Strzałka w prawo (buduje na poprzednich)
```

Każda faza wymaga:
- Napisania testów jednostkowych
- Aktualizacji dokumentacji `jakdziala.md`
- Przetestowania przez uruchomienie aplikacji
