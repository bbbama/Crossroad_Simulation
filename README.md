# Symulacja inteligentnych świateł na skrzyżowaniu

Ten projekt to program, który steruje ruchem na skrzyżowaniu czterech dróg (Północ, Południe, Wschód, Zachód). Nie jest to zwykły automat, który zmienia światła co 30 sekund. System patrzy na to, ile aut stoi w kolejkach i tak ustawia fazy, żeby nikt nie stał na czerwonym bez sensu.

## Jak to działa w praktyce

Skrzyżowanie obsługuje jazdę prosto, skręty w prawo i lewo. Żeby było bezpiecznie, ruch jest podzielony na 6 głównych faz. W danej chwili zielone mają tylko te auta, które ze sobą nie kolidują.

Kolejność faz wygląda tak:
1. Jazda prosto i w prawo dla dróg Północ i Południe.
2. Lewoskręt z drogi Północnej.
3. Lewoskręt z drogi Południowej.
4. Jazda prosto i w prawo dla dróg Wschód i Zachód.
5. Lewoskręt z drogi Wschodniej.
6. Lewoskręt z drogi Zachodniej.

Po każdej fazie zielonej system zapala na chwilę żółte światło, a potem na jeden krok daje czerwone dla wszystkich (tzw. All-Red). To gwarantuje, że skrzyżowanie zdąży się opróżnić, zanim ruszą kolejne auta.

## Dlaczego system jest inteligentny

Program nie trzyma się sztywno czasu. Jeśli faza ma trwać 5 kroków, ale po 2 krokach wszystkie auta już przejechały, system widzi pustą drogę i od razu przełącza światło na żółte dla następnej kolejki. 

Dodatkowo, jeśli na którymś wlocie zrobi się duży korek (powyżej 5 aut), system stara się skrócić obecną fazę, żeby szybciej rozładować ten zator.

## Obsługa programu

Symulacja przyjmuje instrukcje z pliku JSON. Można tam dodawać auta na konkretne drogi i wykonywać kroki (step). 

### Przykład dodania auta:
W JSON-ie podajesz, skąd auto wjeżdża i dokąd chce jechać. System sam przypisze je do odpowiedniego pasa (lewoskręt, prosto lub prawo).

### Wyjście:
Po każdym kroku program wyrzuca listę identyfikatorów aut, które w tym momencie opuściły skrzyżowanie.

## Jak to uruchomić

Projekt jest napisany w Javie z użyciem Mavena.

1. Budowanie projektu: mvn clean install
2. Uruchomienie testów: mvn test
3. Aplikacja posiada też API (Spring Boot), więc można ją uruchomić i wysyłać komendy przez narzędzia typu Postman lub curl pod adres localhost:8080/api/simulation/run.

## Struktura kodu
* IntersectionService: tu siedzi cała logika faz i sprawdzanie, kto może jechać.
* Road: zarządza drogą i dzieli auta na odpowiednie pasy.
* Lane: zwykła kolejka aut na konkretnym pasie.
* TrafficLight: proste stany świateł (RED, YELLOW, GREEN).
