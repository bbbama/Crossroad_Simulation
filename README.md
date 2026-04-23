# Symulacja inteligentnych świateł drogowych

Program to symulator skrzyżowania czterech dróg (północ, południe, wschód, zachód). System sam decyduje, jak długo ma się świecić zielone światło, żeby nikt nie stał niepotrzebnie na pustej drodze.

## Co zostało zrobione

W programie zaimplementowałem:
- Pełne skrzyżowanie z czterema drogami i wieloma pasami ruchu.
- Inteligentny algorytm, który nie marnuje czasu na puste drogi i sam zmienia światła tam, gdzie stoi najwięcej aut.
- Zielone strzałki do skrętu w prawo, które działają zgodnie z przepisami.
- System wyboru pasa, który rozkłada auta jadące prosto na dwa różne pasy, żeby kolejka była mniejsza.
- Obsługę plików JSON do masowego dodawania aut i wykonywania kroków symulacji.
- Serwer HTTP, dzięki któremu można sterować symulacją na żywo.

## Jak działa algorytm

System działa w turach (krokach). W każdym kroku sprawdza, ile aut stoi na pasach i jakie mają światło.

Inteligentne sterowanie polega na dwóch rzeczach:
1. Pomijanie pustych faz: Jeśli na drogach, które mają mieć zielone, nikt nie stoi, system od razu przełącza się na kolejną fazę.
2. Skracanie czasu: Jeśli auta na zielonym już przejechały, a na innych drogach ktoś czeka (lub zrobił się tam duży korek), system szybciej zmienia światło na żółte.

Wprowadzone fazy ruchu:
- P1 i P4: Jazda prosto dla głównych kierunków (Północ-Południe oraz Wschód-Zachód).
- P2, P3, P5, P6: Lewoskręty dla każdego kierunku.
- Zielone strzałki: Pozwalają skręcać w prawo w trakcie trwania lewoskrętów na innych drogach. Jeśli jednak auto na pasie ze strzałką chce jechać prosto, to zgodnie z przepisami stoi i blokuje przejazd innym.

## Testy

Program posiada zestaw automatycznych testów. Sprawdzają one, czy:
- Auta trafiają na właściwe pasy zależnie od tego, gdzie chcą jechać.
- Światła zmieniają się w bezpiecznej kolejności i nie ma kolizji.
- Zielona strzałka poprawnie przepuszcza skręcających, ale zatrzymuje tych jadących prosto.
- Algorytm dobrze reaguje na puste drogi i korki.

Aby uruchomić testy, wpisz w terminalu: mvn test.

## Wymagania i uruchomienie

Do działania potrzebujesz Javy w wersji 17 oraz Mavena.

1. Budowanie programu:
Wpisz w terminalu: mvn clean package

2. Uruchomienie z plikami JSON:
java -jar target/app.jar input.json output.json

Program przeczyta listę komend z pierwszego pliku i zapisze wyniki do drugiego.

## Obsługa przez HTTP

Aplikacja po uruchomieniu działa też jako serwer. Możesz wysyłać do niej komendy za pomocą narzędzia curl.

Przykład dodania samochodu:
curl -X POST http://localhost:8080/api/simulation/vehicle -H "Content-Type: application/json" -d "{\"vehicleId\": \"car1\", \"startRoad\": \"NORTH\", \"endRoad\": \"SOUTH\"}"

Przykład wykonania kroku symulacji:
curl -X POST http://localhost:8080/api/simulation/step

Przykład wysłania całej listy komend naraz:
curl -X POST http://localhost:8080/api/simulation/run -H "Content-Type: application/json" -d "{\"commands\": [{\"type\": \"addVehicle\", \"vehicleId\": \"v1\", \"startRoad\": \"NORTH\", \"endRoad\": \"SOUTH\"}, {\"type\": \"step\"}]}"

Przykład sprawdzenia stanu kolejek:
curl -X GET http://localhost:8080/api/simulation/status
