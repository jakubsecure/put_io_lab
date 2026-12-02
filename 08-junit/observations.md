# Notatki z laboratorium

## Ocena początkowego testu

- Dlaczego asercja nie wystarcza do sprawdzenia rabatu:

W teśnie nie jest sprawdzane, czy obliczona cena jest zgodna z pełną specyfikacją
(uwzględnienie poziomu, abonamentu i rabatu), a jedynie warunek nieujemności. 

Przykład:

Jeśli dla ceny 1000 groszy i poziomu SILVER zostanie zwrócona wartość 1000, to test przejdzie, mimo że prawidłowa wartość ceny po uwzględnieniu poziomu to 900. 
## Przypadki przed pisaniem testów

| Dane wejściowe | Oczekiwany wynik ze specyfikacji | Wykrywany błąd |
| --- | --- | --- |
| 4999, STANDARD, False | 4999 | odejmowanie stałego rabatu powyżej 5000 |
| 5000, STANDARD, False | 4500 | odejmowanie stałego rabatu powyżej 5000 |
| 5001, STANDARD, False | 4501 | odejmowanie stałego rabatu powyżej 5000 |
| 4000, SILVER, False | 3600 | rabat za poziom lojalności SILVER |
| 4000, GOLD, False | 3200 | rabat za poziom lojalności GOLD |
| 4000, GOLD, True | 0 | zerowa opłata przy abonamencie |
| 6000, STANDARD, True | 0 | zerowa opłata przy abonamencie |
| 5500, SILVER, False | 4450 | uzananie rabatu 500 po obniżce procentowej (w skutek czego cena jest pod progiem) |
| 0, STANDARD, False | 0 | sprawdzenie granicy dozwolonej ceny, wartość nieujemna |
| 1 000 000, STANDARD, False | 1 000 000 | sprawdzenie granicy dozwolonej ceny |
| -1, STANDARD, False | IllegalArgumentException | sprawdzenie granicy dozwolonej ceny |
| 1 000 001, STANDARD, False | IllegalArgumentException | sprawdzenie granicy dozwolonej ceny |
| -1, STANDARD, True | IllegalArgumentException | spraVwdzenie granicy dozwolonej ceny |
| 1 000 001, STANDARD, True | IllegalArgumentException | sprawdzenie granicy dozwolonej ceny |

## Naprawa błędu

- Reguła naruszona przez kod: rabat -500 naliczany od wartości co najmniej 5000
- Test, który był czerwony przed poprawką: standardCustomerGetsFlatDiscountOnlyFromThreshold
- Wynik oczekiwany i otrzymany przed poprawką: 5000;STANDARD;false (dane), 4500(w. oczekiwany), 5000(w. otrzymany) 

## Przegląd propozycji testów

| Propozycja | Oczekiwany wynik ze specyfikacji | Decyzja i uzasadnienie |
| --- | --- | --- |
| silverAtThreshold | 4000 | Wynik przwidywany: 4500 (odrzucenie, błędny wynik -> brak uwzględnienia zniżki -500) |
| goldGetsDiscount | 4300 | Wynik przewidywany: <6000 (odrzucenie, możliwość otrzymania wyniku nieprawidłowego, np. 5500) |
| subscriberPaysNothing | 0 | Wynik przywidywany: 0 (odrzucenie, reguła już uwzględniona w testach: subscriberPaysZeroRegardlessOfLevelAndPrice) |

- Błędna cena, którą przepuściłaby słaba asercja (jeśli dotyczy):
- Dodany przypadek lub istniejące testy sprawdzające te same zachowania:

## Mockito

- Co daje `verify` ponad asercję wyniku: assertEquals sprawdza tylko cenę wynikową, a verify to, że usługa faktycznie zapytała katalog o book-42. Bez niego test nie wychwyciłby usługi, która dla abonenta pomija pobranie ceny i od razu zwraca 0.
- Czego te testy nie dowodzą o prawdziwym katalogu: mock zwraca to, co mu każemy. Nie wiemy więc, czy prawdziwy katalog zwraca ceny w groszach (a nie w złotych czy jako double), jak zachowuje się dla nieistniejącego identyfikatora, ile trwa zapytanie ani czy w razie awarii rzuca właśnie IllegalStateException.
- Propozycja testu integracyjnego: uruchomić PricingService z prawdziwą implementacją PriceCatalog na testowej bazie danych, np. w kontenerze. Załadować audiobook book-42 z ceną 6000 groszy i sprawdzić, że quote("book-42", SILVER, false) zwraca 4900. Test sprawdziłby to, czego mock nie sprawdza: faktyczny format i jednostkę ceny w bazie oraz mapowanie rekordu na long. Można też zasymulować niedostępną bazę i sprawdzić, jaki wyjątek naprawdę dociera do wywołującego.
