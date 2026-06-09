# MediaLab - system rezerwacji sprzetu

## Opis klas

- Main - menu i odczyt danych z konsoli, tworzy dane startowe.
- Student - dane studenta i jego punkty lojalnosciowe.
- Equipment - abstrakcyjna klasa bazowa sprzetu, wspolne pola i metoda ceny.
- LaptopSet - zestaw laptopowy, wlasny sposob liczenia ceny.
- CameraKit - zestaw kamerowy, wlasny sposob liczenia ceny.
- Reservation - laczy studenta, sprzet, liczbe dni i status, liczy koszt.
- ReservationService - logika programu: rezerwacje, zwroty, raporty.
- LoyaltyDiscountPolicy - znizka 10% dla studenta z min. 100 punktami.
- ReservationException - wyjatek dla blednych danych.

## Interfejsy

- Displayable - zwraca opis obiektu do wypisania. Implementuja: Equipment (czyli tez LaptopSet i CameraKit) oraz Reservation.
- DiscountPolicy - sposob naliczania znizki. Implementuje: LoyaltyDiscountPolicy.

## Polimorfizm

Sprzet trzymany jest w jednej liscie List<Equipment>. Przy wypisywaniu wolane jest calculateDailyPrice() i mimo ze typ zmiennej to Equipment, uruchamia sie wersja z LaptopSet albo CameraKit. Kazdy typ liczy cene po swojemu.

## Zapis konsoli

```
Wybor: 3
Podaj id studenta: S001
Podaj id sprzetu: E003
Podaj liczbe dni: 3
Utworzono rezerwacje R001.
Sprzet: Sony Content Kit
Koszt: 364,50 PLN
Status: ACTIVE

Wybor: 4
Podaj id rezerwacji: R001
Zwrocono sprzet. Student otrzymal 36 punkty lojalnosciowe.
```
