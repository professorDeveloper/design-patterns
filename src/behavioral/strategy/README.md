# Strategy (Strategiya)

> **Turkum:** Behavioral · **Misol:** [`taxi`](taxi): taksi narxini tanlangan tarifga qarab hisoblash

**Strategy**: bitta vazifani bajarishning bir nechta usulini (algoritmini) alohida klasslarga ajratadi va
ularni dastur ishlab turganda bir-biri bilan almashtirishga imkon beradi. Asosiy obyekt (Context) "qanday
hisoblash kerak"ligini bilmaydi. U ishni o'ziga berilgan strategiyaga topshiradi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: taxi](#4-misol-taxi)
5. [Kotlin'da Strategy: interfeys, `fun interface` va lambda](#5-kotlinda-strategy-interfeys-fun-interface-va-lambda)
6. [Qachon ishlatiladi / qachon kerak emas](#6-qachon-ishlatiladi--qachon-kerak-emas)
7. [Afzalliklari va kamchiliklari](#7-afzalliklari-va-kamchiliklari)
8. [O'xshash patternlar bilan farqi](#8-oxshash-patternlar-bilan-farqi)
9. [Ishga tushirish](#9-ishga-tushirish)

---

## 1. Muammo

Taksi ilovasida bitta safar narxi tarifga qarab har xil hisoblanadi: Economy, Comfort, Business, tungi
tarif... Eng oddiy yechim bitta katta `when`:

```kotlin
fun price(ride: Ride, tariff: String): Long = when (tariff) {
    "economy" -> 5_000 + (ride.distanceKm * 2_000).roundToLong() + ride.durationMin * 300
    "comfort" -> 8_000 + (ride.distanceKm * 2_800).roundToLong() + ride.durationMin * 400
    "business" -> maxOf(40_000, 15_000 + (ride.distanceKm * 4_500).roundToLong() + ride.durationMin * 600)
    else -> error("Unknown tariff: $tariff")
}
```

Dastlab bu ishlaydi, lekin loyiha o'sgani sari muammolar chiqadi:

- **Har bir yangi tarif** (tungi, bayram, "ayollar uchun", promo-kod) shu funksiyani **o'zgartirishni** talab
  qiladi. Bu **Open/Closed Principle**'ga zid: tayyor, test qilingan kodni qayta-qayta ochamiz.
- Funksiya kattalashadi, formulalar bir-biriga aralashadi va bitta joydagi xato boshqa tariflarni ham buzishi mumkin.
- Har bir formulani **alohida test qilish** qiyin.
- Tarifni tashqaridan (masalan, marketing bo'limi yangi aksiya qo'shganda) kodni o'zgartirmasdan qo'shib bo'lmaydi.

## 2. Yechim g'oyasi

Har bir hisoblash usulini **alohida klassga** chiqaramiz. Ularning hammasi bitta umumiy interfeysni
(`FareStrategy`) amalga oshiradi. Buyurtma (`TaxiOrder`) formulani bilmaydi. U faqat *"narxni hisoblab ber"*
deydi, kim hisoblashini esa tashqaridan berishadi va xohlagan payt almashtirishadi.

> **Hayotiy o'xshatish: navigator.** Manzil bitta, lekin yo'lni "piyoda", "mashinada" yoki "jamoat
> transportida" strategiyasi bilan hisoblash mumkin. Tugmani bossangiz faqat **strategiya** almashadi.
> Xarita, manzil va navigatorning o'zi o'zgarmaydi.

## 3. Tuzilma

| Rol                   | Vazifasi                                                              | Loyihadagi klass                                   |
|:----------------------|:----------------------------------------------------------------------|:---------------------------------------------------|
| **Strategy**          | Barcha algoritmlar uchun umumiy shartnoma                             | `FareStrategy` (`fun interface`)                   |
| **Concrete Strategy** | Bitta aniq algoritm                                                   | `EconomyFare`, `ComfortFare`, `BusinessFare`, lambda |
| **Context**           | Strategiyaga havola saqlaydi va ishni unga topshiradi, almashtirishga ruxsat beradi | `TaxiOrder`                          |
| **Client**            | Qaysi strategiya kerakligini tanlaydi va Context'ga beradi            | `Main.kt`                                          |

---

## 4. Misol: taxi

### 4.1. Topshiriq

> Taksi buyurtmasi narxini hisoblaydigan tizim yarating. Narx tanlangan tarifga bog'liq.
>
> - `Ride`: safar ma'lumotlari (`from`, `to`, `distanceKm`, `durationMin`).
> - `FareStrategy`: `calculate(ride): Long` metodiga ega interfeys.
> - Uchta tarif: `EconomyFare`, `ComfortFare`, `BusinessFare` (Business uchun minimal narx 40 000 so'm).
> - `TaxiOrder`: safarni va joriy tarifni saqlaydi, `changeTariff()` bilan tarifni almashtiradi, `price()` bilan narxni qaytaradi.
> - Qo'shimcha: yangi klass yozmasdan, lambda orqali "tungi tarif" (Economy × 1.25) qo'shing.
> - `TaxiOrder` ichida `if`/`when` orqali tarif tanlanmasligi kerak.

### 4.2. Fayllar va rollar

| Fayl                                                       | Rol                   | Vazifasi                                                     |
|:-----------------------------------------------------------|:----------------------|:-------------------------------------------------------------|
| [`Ride.kt`](taxi/Ride.kt)                                  | Ma'lumot modeli       | `data class`: qayerdan, qayerga, masofa (km), vaqt (min)     |
| [`FareStrategy.kt`](taxi/FareStrategy.kt)                  | **Strategy**          | `fun interface`: `calculate(ride: Ride): Long`               |
| [`tariffs/EconomyFare.kt`](taxi/tariffs/EconomyFare.kt)    | **Concrete Strategy** | 5 000 + 2 000 × km + 300 × min                               |
| [`tariffs/ComfortFare.kt`](taxi/tariffs/ComfortFare.kt)    | **Concrete Strategy** | 8 000 + 2 800 × km + 400 × min                               |
| [`tariffs/BusinessFare.kt`](taxi/tariffs/BusinessFare.kt)  | **Concrete Strategy** | max(40 000, 15 000 + 4 500 × km + 600 × min)                 |
| [`TaxiOrder.kt`](taxi/TaxiOrder.kt)                        | **Context**           | Joriy strategiyani saqlaydi, `price()` chaqiruvini unga uzatadi |
| [`Money.kt`](taxi/Money.kt)                                | Yordamchi             | `Long.toSom()`: `30600` → `"30 600 so'm"`                    |
| [`Main.kt`](taxi/Main.kt)                                  | **Client**            | Tariflarni tanlaydi, almashtiradi, natijani chiqaradi        |

### 4.3. Klass diagrammasi

![Strategy: klass diagrammasi](../../../assets/behavioral/strategy-class.png)

`TaxiOrder` → `FareStrategy` bog'lanishi **aggregation** (`◇`): strategiya tashqaridan beriladi va istalgan
payt boshqasiga almashtiriladi. Pastdagi to'rtta klass bir xil interfeysni amalga oshiradi, shuning uchun
`TaxiOrder` uchun ularning farqi yo'q.

### 4.4. Kod tahlili

**`FareStrategy.kt`**: bitta abstrakt metodli `fun interface`. Uni klass bilan ham, lambda bilan ham
amalga oshirish mumkin.

```kotlin
fun interface FareStrategy {
    fun calculate(ride: Ride): Long
}
```

**`EconomyFare.kt`**: aniq strategiya. Formula va uning konstantalari shu klass ichida yashiringan:

```kotlin
class EconomyFare : FareStrategy {
    override fun calculate(ride: Ride): Long =
        BASE + (ride.distanceKm * PER_KM).roundToLong() + ride.durationMin * PER_MINUTE

    private companion object {
        const val BASE = 5_000L
        const val PER_KM = 2_000.0
        const val PER_MINUTE = 300L
    }
}
```

**`BusinessFare.kt`**: o'z qoidasiga ega strategiya. Narx hech qachon 40 000 dan past bo'lmaydi.
Bu qoida faqat shu klassda yozilgan, boshqa tariflar undan bexabar:

```kotlin
override fun calculate(ride: Ride): Long {
    val fare = BASE + (ride.distanceKm * PER_KM).roundToLong() + ride.durationMin * PER_MINUTE
    return maxOf(fare, MIN_FARE)
}
```

**`TaxiOrder.kt`**: Context. Unda **bitta ham `if` yoki `when` yo'q**, u shunchaki joriy strategiyaga murojaat qiladi:

```kotlin
class TaxiOrder(
    private val ride: Ride,
    private var fareStrategy: FareStrategy,
) {
    fun changeTariff(strategy: FareStrategy) {
        fareStrategy = strategy
    }

    fun price(): Long = fareStrategy.calculate(ride)
}
```

**`Main.kt`**: Client. Tariflar `Map`da turadi. To'rtinchi tarif yangi klass emas, **lambda**:

```kotlin
val tariffs = linkedMapOf(
    "Economy" to EconomyFare(),
    "Comfort" to ComfortFare(),
    "Business" to BusinessFare(),
    "Night (Economy x1.25)" to FareStrategy { (EconomyFare().calculate(it) * 1.25).roundToLong() },
)

val order = TaxiOrder(ride, EconomyFare())
tariffs.forEach { (name, strategy) ->
    order.changeTariff(strategy)
    println("%-22s %s".format(name, order.price().toSom()))
}
```

Bitta `order` obyekti qayta yaratilmaydi. Har aylanishda faqat uning strategiyasi almashadi.

### 4.5. Qanday ishlaydi

![Strategy: ketma-ketlik diagrammasi](../../../assets/behavioral/strategy-sequence.png)

1. `Main` `TaxiOrder`ni `EconomyFare` bilan yaratadi.
2. `price()` chaqirilganda `TaxiOrder` hisobni `EconomyFare.calculate(ride)`ga topshiradi.
3. `changeTariff(BusinessFare())`: endi xuddi shu `price()` chaqiruvi `BusinessFare`ga boradi.
4. `TaxiOrder` kodi bir harf ham o'zgarmadi, natija esa boshqa.

`Chilonzor → Amir Temur xiyoboni` (9.5 km, 22 min) safari uchun hisob:

| Tarif     | Formula                                     | Hisob                          | Natija       |
|:----------|:--------------------------------------------|:-------------------------------|-------------:|
| Economy   | 5 000 + 2 000 × km + 300 × min              | 5 000 + 19 000 + 6 600         | 30 600 so'm  |
| Comfort   | 8 000 + 2 800 × km + 400 × min              | 8 000 + 26 600 + 8 800         | 43 400 so'm  |
| Business  | max(40 000, 15 000 + 4 500 × km + 600 × min) | 15 000 + 42 750 + 13 200      | 70 950 so'm  |
| Night     | Economy × 1.25 (lambda)                     | 30 600 × 1.25                  | 38 250 so'm  |

Qisqa safarda (1.2 km, 4 min) Business formulasi 22 800 beradi, lekin `BusinessFare`ning o'z qoidasi uni
**40 000** gacha ko'taradi.

### 4.6. Natija

`behavioral.strategy.taxi.MainKt` ishga tushirilganda (haqiqiy natija):

```
Chilonzor -> Amir Temur xiyoboni | 9.5 km | 22 min
Economy                30 600 so'm
Comfort                43 400 so'm
Business               70 950 so'm
Night (Economy x1.25)  38 250 so'm
----------------------------------------
Oybek -> Kosmonavtlar | 1.2 km | 4 min
Economy                8 600 so'm
Business (min 40 000)  40 000 so'm
```

### 4.7. Talablar bo'yicha tekshiruv

| Talab                                                      | Holati | Qayerda                        |
|:-----------------------------------------------------------|:------:|:-------------------------------|
| `Ride` modeli                                              | ✅     | `Ride.kt`                      |
| `FareStrategy` interfeysi                                  | ✅     | `FareStrategy.kt`              |
| Economy / Comfort / Business tariflari                     | ✅     | `tariffs/`                     |
| Business minimal narxi 40 000                              | ✅     | `BusinessFare.kt`, `maxOf(...)` |
| `TaxiOrder.changeTariff()` va `price()`                    | ✅     | `TaxiOrder.kt`                 |
| Lambda orqali tungi tarif                                  | ✅     | `Main.kt`                      |
| `TaxiOrder` ichida `if`/`when` yo'q                        | ✅     | `TaxiOrder.kt`                 |

---

## 5. Kotlin'da Strategy: interfeys, `fun interface` va lambda

Kotlin'da strategiyani uch xil yozish mumkin:

```kotlin
class EconomyFare : FareStrategy { override fun calculate(ride: Ride) = ... }

val night = FareStrategy { ride -> (EconomyFare().calculate(ride) * 1.25).roundToLong() }

class TaxiOrder(private val ride: Ride, private var fare: (Ride) -> Long)
```

1. **Klass.** Formula murakkab bo'lsa, konstantalar yoki holat (masalan, kurs, sozlamalar) kerak bo'lsa.
2. **`fun interface` + lambda.** Bir martalik, kichik strategiyalar uchun. Interfeys nomi (`FareStrategy`)
   kodni o'qishni osonlashtiradi va Java'dan ham ishlatish mumkin.
3. **Funksiya turi `(Ride) -> Long`.** Eng qisqa yo'l, lekin nom yo'qligi sababli katta loyihada
   "bu funksiya nima qiladi?" degan savol tug'iladi.

Loyihada 1 va 2 birlashtirilgan: `FareStrategy` `fun interface` bo'lgani uchun tariflar ham klass, ham lambda bo'la oladi.

Kotlin standart kutubxonasidagi tanish misol: `list.sortedWith(comparator)`. Bunda `Comparator` strategiya
vazifasini bajaradi, saralash algoritmi esa o'zgarmaydi.

## 6. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- Bir vazifaning bir nechta varianti bor va ular **runtime'da** tanlanadi yoki almashtiriladi: narx/chegirma
  hisoblash, to'lov usuli, saralash, siqish (zip/gzip), eksport (PDF/Excel/CSV), marshrut qurish.
- Katta `when`/`if-else` zanjiri bir xil vazifaning variantlarini tanlayapti.
- Algoritm tafsilotlarini (konstantalar, yordamchi metodlar) asosiy klassdan yashirish kerak.

**Kerak emas:**

- Variantlar 2 ta, ular hech qachon o'zgarmaydi. Oddiy `if` yetarli.
- Algoritm faqat bitta joyda, bir marta ishlatiladi.

## 7. Afzalliklari va kamchiliklari

| Afzalliklari                                                         | Kamchiliklari                                                  |
|:---------------------------------------------------------------------|:---------------------------------------------------------------|
| **Open/Closed**: yangi tarif uchun bitta yangi klass yoki lambda yetarli | Klasslar soni ko'payadi                                    |
| Algoritmlar bir-biridan va Context'dan ajratilgan                    | Client strategiyalar orasidagi farqni bilishi kerak            |
| Har bir strategiyani alohida test qilish oson                        | Hamma strategiya bir xil interfeysga moslashishi kerak (ba'zilariga ortiqcha parametr kerak bo'lmasligi mumkin) |
| Runtime'da almashtirish mumkin                                       | Juda oddiy holatlarda ortiqcha murakkablik                     |
| Meros o'rniga **kompozitsiya**                                       |                                                                |

## 8. O'xshash patternlar bilan farqi

| Pattern                                   | O'xshashligi                                     | Farqi                                                                                   |
|:------------------------------------------|:-------------------------------------------------|:----------------------------------------------------------------------------------------|
| [**State**](../state/README.md)           | Ikkalasida ham Context ishni almashtiriladigan obyektga topshiradi | State'da holatlar **bir-birini biladi** va Context'ni o'zlari keyingi holatga o'tkazadi (`Created → Paid → Shipped`). Strategy'da strategiyalar mustaqil, ularni **Client tanlaydi** |
| [**Command**](../command/README.md)       | Ikkalasi ham amalni obyektga o'raydi             | Command: **nima** qilish kerak (amal + qabul qiluvchi, navbatga qo'yish, undo). Strategy: bitta ishni **qanday** qilish kerak |
| **Template Method**                       | Algoritm variantlari                             | Template Method **meros** orqali ishlaydi (skelet ota-klassda). Strategy **kompozitsiya** orqali, runtime'da almashadi |
| [**Bridge**](../../structural/bridge/README.md) | Ikkalasi ham "interfeys + almashtiriladigan implementatsiya" | Bridge **structural**: ikki ierarxiyani mustaqil rivojlantiradi. Strategy **behavioral**: bitta algoritmni almashtiradi |

## 9. Ishga tushirish

**IntelliJ IDEA:** [`taxi/Main.kt`](taxi/Main.kt) faylini oching va `main` yonidagi yashil ▶ tugmasini bosing.

**Terminal:**

```bash
./gradlew runPattern -PmainClass=behavioral.strategy.taxi.MainKt
```
