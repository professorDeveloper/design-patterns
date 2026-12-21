# Facade (Fasad)

> **Turkum:** Structural · **Misol:** [`travel_example`](travel_example): sayohatni bron qilish (mehmonxona, reys, to'lov)

**Facade** murakkab tizimlar to'plami oldiga **bitta oddiy interfeys** qo'yadi. Mijoz faqat facade bilan
gaplashadi, facade esa ichkarida kerakli tizimlarni to'g'ri tartibda chaqiradi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: travel_example](#4-misol-travel_example)
5. [Qachon ishlatiladi / qachon kerak emas](#5-qachon-ishlatiladi--qachon-kerak-emas)
6. [Afzalliklari va kamchiliklari](#6-afzalliklari-va-kamchiliklari)
7. [Kod bo'yicha eslatmalar](#7-kod-boyicha-eslatmalar)
8. [O'xshash patternlar bilan farqi](#8-oxshash-patternlar-bilan-farqi)
9. [Ishga tushirish](#9-ishga-tushirish)
10. [Qisqacha xulosa](#10-qisqacha-xulosa)

---

## 1. Muammo

Sayohatni rasmiylashtirish uchun bir nechta alohida tizim bilan ishlash kerak:

- mehmonxonani bron qilish (`HotelBooking`);
- aviareysni bron qilish (`FlightBooking`);
- to'lov qilish (`Payment`).

Bekor qilishda esa uchalasini ham teskari amal bilan chaqirish kerak.

Facade bo'lmasa, mijoz kod har bir tizimni o'zi yaratishi va to'g'ri tartibda chaqirishi kerak:

```kotlin
val hotel = HotelBooking(recipient)
val flight = FlightBooking(recipient)
val payment = Payment(recipient)

hotel.bookHotel()
flight.bookFlight()
payment.makePayment()
```

Bu kod sayohat bron qilinadigan har bir joyda takrorlanadi. Mijoz kod esa ichki tizimlarning
hammasini bilishga majbur bo'ladi. Ertaga yana bitta qadam qo'shilsa (masalan, sug'urta), hamma joyni
o'zgartirish kerak bo'ladi.

## 2. Yechim g'oyasi

**Facade** murakkab tizimlar to'plami oldiga **bitta oddiy interfeys** qo'yadi. Mijoz faqat
facade bilan gaplashadi, facade esa ichkarida kerakli tizimlarni to'g'ri tartibda chaqiradi.

> **Hayotiy o'xshatish: turagentlik.** Siz "menga sayohat kerak" deysiz, agentlik esa mehmonxona, chipta
> va to'lovni o'zi hal qiladi.

## 3. Tuzilma

| Rol           | Vazifasi                                                                    | Loyihadagi klass                          |
|:--------------|:----------------------------------------------------------------------------|:------------------------------------------|
| **Facade**    | Subsystem'larni biladi, ularni to'g'ri tartibda chaqiradigan sodda metodlar beradi | `TravelFacade`                     |
| **Subsystem** | Haqiqiy ishni bajaradi. Facade haqida hech narsa bilmaydi                   | `HotelBooking`, `FlightBooking`, `Payment` |
| **Client**    | Subsystem'lar o'rniga faqat Facade bilan ishlaydi                           | `Main.kt`                                 |

## 4. Misol: travel_example

### 4.1. Fayllar va rollar

| Fayl                                                    | Pattern'dagi roli | Vazifasi                                                           |
|:--------------------------------------------------------|:------------------|:-------------------------------------------------------------------|
| [`Recipient.kt`](travel_example/Recipient.kt)           | Ma'lumot modeli   | `data class`: `id`, `name`, `age`. Sayohat kim uchun ekanini bildiradi |
| [`HotelBooking.kt`](travel_example/HotelBooking.kt)     | **Subsystem**     | `bookHotel()`, `cancelHotel()`                                     |
| [`FlightBooking.kt`](travel_example/FlightBooking.kt)   | **Subsystem**     | `bookFlight()`, `cancelFlight()`                                   |
| [`Payment.kt`](travel_example/Payment.kt)               | **Subsystem**     | `makePayment()`, `refundPayment()`                                 |
| [`TravelFacade.kt`](travel_example/TravelFacade.kt)     | **Facade**        | Uchala tizimni yaratadi va ikkita oddiy metod beradi: `bookTravel()`, `cancelTravel()` |
| [`Main.kt`](travel_example/Main.kt)                     | **Client**        | Faqat `TravelFacade` bilan ishlaydi                                |

### 4.2. Klass diagrammasi

![Facade — klass diagrammasi](../../../assets/structural/facade-class.png)

*`Main` faqat `TravelFacade` ni biladi. Uchta subsystem va `Recipient` uning orqasida yashiringan.*

To'la romb uchli chiziq (composition) shuni bildiradi: tizim obyektlarini `TravelFacade` **o'zi yaratadi**
va ularga egalik qiladi.

### 4.3. Kod tahlili

**Subsystem klasslar** (`HotelBooking`, `FlightBooking`, `Payment`) bir-biridan mustaqil. Ular
facade haqida hech narsa bilmaydi. Har biri konstruktorda `Recipient` qabul qiladi va o'z ishini
bajaradi:

```kotlin
class HotelBooking(private val recipient: Recipient) {
    fun bookHotel() { println("Hotel booked for ${recipient.name}") }
    fun cancelHotel() { println("Hotel booking canceled for ${recipient.name}") }
}
```

> Parcha qisqartirilgan: asl faylda metod tanalari alohida qatorlarda yozilgan.

**`TravelFacade.kt`**: pattern'ning markazi.

```kotlin
class TravelFacade(private val recipient: Recipient) {
    private val hotelBooking = HotelBooking(recipient)
    private val flightBooking = FlightBooking(recipient)
    private val payment = Payment(recipient)

    fun bookTravel() {
        hotelBooking.bookHotel()
        flightBooking.bookFlight()
        payment.makePayment()
    }

    fun cancelTravel() {
        hotelBooking.cancelHotel()
        flightBooking.cancelFlight()
        payment.refundPayment()
    }
}
```

- Subsystem obyektlari `private`, ya'ni tashqaridan facade orqali ko'rinmaydi.
- `bookTravel()` uchta chaqiruvni bitta amalga birlashtiradi va **tartibni** belgilaydi.
- `cancelTravel()` teskari amallarni (bekor qilish, pulni qaytarish) bajaradi.

**`Main.kt`**: mijoz kod ikki qatorga qisqardi:

```kotlin
val recipient = Recipient(1, "John Doe", 30)
val travelFacade = TravelFacade(recipient)

println("Booking travel...")
travelFacade.bookTravel()

println("\nCanceling travel...")
travelFacade.cancelTravel()
```

`Main` na `HotelBooking`ni, na `FlightBooking`ni, na `Payment`ni import qiladi yoki biladi.

### 4.4. Qanday ishlaydi

![Facade — bookTravel() va cancelTravel() chaqiruvlari](../../../assets/structural/facade-sequence.png)

*Mijoz ikkita chaqiruv qiladi, facade esa har biri uchun uchta subsystem metodini ketma-ket chaqiradi.*

1. `Main` `bookTravel()` ni chaqiradi.
2. `TravelFacade` navbat bilan `bookHotel()`, `bookFlight()`, `makePayment()` ni chaqiradi.
3. `Main` `cancelTravel()` ni chaqiradi.
4. `TravelFacade` xuddi shu tartibda `cancelHotel()`, `cancelFlight()`, `refundPayment()` ni chaqiradi.

### 4.5. Natija

`structural.facade.travel_example.MainKt` ishga tushirilganda (haqiqiy natija):

```
Booking travel...
Hotel booked for John Doe
Flight booked for John Doe
Payment made for John Doe

Canceling travel...
Hotel booking canceled for John Doe
Flight booking canceled for John Doe
Payment refunded for John Doe
```

## 5. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- Bir ssenariy uchun bir nechta klassni ma'lum tartibda chaqirish kerak bo'lsa va bu kod ko'p joyda
  takrorlansa (bron qilish, ro'yxatdan o'tish, buyurtmani rasmiylashtirish).
- Murakkab kutubxona yoki eski (legacy) tizim ustiga sodda API qo'yish kerak bo'lsa.
- Tizimni qatlamlarga ajratishda: har bir qatlamga bitta "kirish eshigi" berish uchun.

**Kerak emas:**

- Faqat bitta subsystem bo'lsa: facade shunchaki ortiqcha qatlam bo'lib qoladi.
- Mijozga subsystem'larning nozik sozlamalari doim kerak bo'lsa: facade baribir chetlab o'tiladi.

## 6. Afzalliklari va kamchiliklari

**Afzalliklari:**

- **Soddalik.** Mijoz uchta tizim o'rniga bitta klass va ikkita metod bilan ishlaydi.
- **Loose coupling.** Mijoz ichki tizimlarga bog'lanmagan. Masalan `Payment` ichi o'zgarsa, `Main` ga
  ta'sir qilmaydi.
- **Tartib bir joyda.** "Avval mehmonxona, keyin reys, keyin to'lov" degan qoida faqat
  `TravelFacade` ichida yozilgan va har joyda takrorlanmaydi.
- **Kengaytirish oson.** Yangi qadam (masalan `InsuranceBooking`) qo'shilsa, faqat facade
  o'zgaradi, mijoz kod esa o'zgarmaydi.

**Kamchiliklari:**

- Facade'ga juda ko'p mas'uliyat yuklansa, u **"God object"**ga aylanib qolishi mumkin.
- Facade faqat eng ko'p ishlatiladigan ssenariylarni beradi. Nozik sozlash kerak bo'lsa, baribir
  subsystem bilan to'g'ridan-to'g'ri ishlashga to'g'ri keladi. Facade buni taqiqlamaydi:
  `HotelBooking`, `FlightBooking` va `Payment` hamon `public` klasslar.

## 7. Kod bo'yicha eslatmalar

Bular xato emas, kod to'g'ri ishlaydi. Keyinchalik o'ylab ko'rish mumkin bo'lgan joylar:

- Subsystem obyektlari facade **ichida yaratiladi**. Shu sababli test paytida ularni soxta (mock)
  obyekt bilan almashtirib bo'lmaydi. Agar kerak bo'lsa, ularni konstruktor orqali berish mumkin
  (dependency injection), standart qiymatlarni esa saqlab qolsa bo'ladi.
- `cancelTravel()` bron qilish bilan bir xil tartibda bekor qiladi. Real tizimlarda bekor qilish
  ko'pincha **teskari tartibda** bajariladi (avval pulni qaytarish, keyin reys, keyin mehmonxona),
  ayniqsa bir qadam xato bersa.
- `Recipient` dagi `id` va `age` maydonlari hozircha ishlatilmayapti. Faqat `name` chiqariladi.
- `TravelFacade(private val recipient: Recipient)`: `recipient` faqat subsystem'larni yaratishda
  ishlatiladi, shuning uchun uni maydon qilmasdan oddiy konstruktor parametri (`val`siz) qilsa ham bo'ladi.

## 8. O'xshash patternlar bilan farqi

| Mezon                     | [Decorator](../decorator/README.md)            | Facade                                            |
|:--------------------------|:-----------------------------------------------|:--------------------------------------------------|
| **Maqsad**                | Obyektga **yangi xatti-harakat qo'shish**      | Murakkab tizimni **soddalashtirish**              |
| **Nechta obyekt bilan ishlaydi** | Bitta obyektni o'raydi                  | Bir nechta turli obyektni birlashtiradi           |
| **Interfeys**             | Asl obyekt bilan **bir xil** (`Order`)         | **Yangi**, soddaroq interfeys (`bookTravel()`)    |
| **Ichma-ich qo'llash**    | Ha, zanjir qilib o'rash mumkin                 | Yo'q, odatda bitta qatlam                         |
| **Mijoz nimani biladi**   | Faqat `Order` interfeysini                     | Faqat `TravelFacade` ni                           |
| **Loyihadagi misol**      | Buyurtma + sovg'a qadoqlash + tezkor yetkazish | Mehmonxona + reys + to'lov = sayohat              |

Loyihadagi boshqa patternlar bilan solishtirsak:

- [**Adapter**](../adapter/README.md): bitta obyektning interfeysini **boshqa, mavjud interfeysga moslaydi**
  (`EmailClient` dan `NotificationService` ga). Facade esa **yangi, sodda** interfeys o'ylab topadi va
  bir nechta obyektni yashiradi.
- [**Mediator**](../../behavioral/mediator/README.md): u ham ko'p obyektni bitta markaz orqali bog'laydi,
  lekin u yerda obyektlar mediator **orqali bir-biri bilan gaplashadi** (ikki tomonlama). Facade'da esa
  aloqa bir tomonlama: mijoz → facade → subsystem, subsystem'lar facade'ni bilmaydi.

## 9. Ishga tushirish

**IntelliJ IDEA:** [`travel_example/Main.kt`](travel_example/Main.kt) faylini oching va `main` funksiyasi
yonidagi yashil ▶ tugmasini bosing.

**Terminal** (loyiha ildizidan):

```bash
./gradlew runPattern -PmainClass=structural.facade.travel_example.MainKt
```

Gradle loglarisiz, faqat dastur natijasini ko'rish uchun: `./gradlew -q --console=plain runPattern -PmainClass=structural.facade.travel_example.MainKt`.

## 10. Qisqacha xulosa

**Facade**: "murakkab tizimlar oldiga bitta oddiy eshik qo'y". `TravelFacade` uchta tizimni yashiradi va
mijozga ikkita tushunarli metod beradi: `bookTravel()` va `cancelTravel()`.
