# Visitor (Tashrif buyuruvchi)

> **Turkum:** Behavioral · **Misol:** [`shop`](shop): savatdagi mahsulotlar uchun QQS, yetkazib berish narxi va chek

**Visitor** obyektlar klasslarini o'zgartirmasdan ular ustida **yangi amallar** qo'shish imkonini beradi.
Har bir amal alohida "visitor" klassga yoziladi, obyektlar esa uni `accept(visitor)` orqali qabul qiladi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: shop](#4-misol-shop)
5. [Double dispatch: `accept()` nima uchun kerak?](#5-double-dispatch-accept-nima-uchun-kerak)
6. [Kotlin'da: Visitor yoki `sealed` + `when`?](#6-kotlinda-visitor-yoki-sealed--when)
7. [Qachon ishlatiladi / qachon kerak emas](#7-qachon-ishlatiladi--qachon-kerak-emas)
8. [Afzalliklari va kamchiliklari](#8-afzalliklari-va-kamchiliklari)
9. [O'xshash patternlar bilan farqi](#9-oxshash-patternlar-bilan-farqi)
10. [Ishga tushirish](#10-ishga-tushirish)

---

## 1. Muammo

Internet-do'kon savatida uch xil mahsulot bor: `Book`, `Electronics` va `Food`. Ular ustida bajarish
kerak bo'lgan amallar esa ko'p va ro'yxat o'sib boradi:

- QQS (soliq) hisoblash;
- yetkazib berish narxi;
- chek satrini chiqarish;
- ertaga: JSON eksport, ombor hisoboti, chegirmalar...

**1-yo'l: har bir amalni modellarning o'ziga qo'shish.**

```kotlin
class Book(...) {
    fun tax(): Long = ...
    fun shippingCost(): Long = ...
    fun receiptLine(): String = ...
}
```

Har bir yangi amal **barcha** mahsulot klasslarini ochib o'zgartirishni talab qiladi. Oddiy `Book`
klassi soliq qonunchiligi, logistika va matn formatlash haqida bilib qoladi, ya'ni **Single
Responsibility** buziladi.

**2-yo'l: hamma joyda `if (item is Book) ... else if (item is Food) ...`.** Bunda tekshiruvlar loyiha
bo'ylab sochilib ketadi. Yangi tur qo'shilsa, qaysidir joyda uni hisobga olish esdan chiqadi.

## 2. Yechim g'oyasi

- Har bir **amal** alohida klass bo'ladi: `TaxVisitor`, `ShippingVisitor`, `ReceiptVisitor`.
- Visitor ichida **har bir mahsulot turi uchun alohida metod** bor: `visitBook`, `visitElectronics`, `visitFood`.
- Mahsulotlarda faqat **bitta** umumiy metod qoladi: `accept(visitor)`. U `visitor.visitXxx(this)` ni chaqiradi
  va shu orqali visitor'ga o'zining aniq turini "aytadi".

> **Hayotiy o'xshatish: soliq inspektori.** Inspektor do'konga, fabrikaga va uyga kiradi. Har birida o'z
> qoidasi bilan hisob-kitob qiladi. Binolar inspektor uchun qayta qurilmaydi. Ertaga yong'in inspektori
> kelsa, u ham xuddi shu binolarni o'z qoidalari bilan tekshiradi. Binolarning vazifasi bitta: eshikni ochish (`accept`).

Visitor kodni **amal bo'yicha** guruhlaydi (jadvaldagi har bir **satr** bitta klass):

|                     | `Book`             | `Electronics`                 | `Food`                                   |
|:--------------------|:-------------------|:------------------------------|:-----------------------------------------|
| **TaxVisitor**      | 0 (QQS yo'q)       | narx × 12%                    | narx × 12%                               |
| **ShippingVisitor** | 10 000             | 20 000 + 5 000 × kg           | tez buziladigan: 25 000, aks holda: 12 000 |
| **ReceiptVisitor**  | `Kitob \| nom (muallif)` | `Elektronika \| nom, kafolat N oy` | `Oziq-ovqat \| nom, N kun saqlanadi` |

Oddiy OOP'da esa kod **tur bo'yicha** (ustunlar bo'yicha) guruhlanadi: `Book` klassi uchala amalni ham o'zida saqlaydi.

## 3. Tuzilma

| Rol                   | Vazifasi                                                                 | Loyihadagi klass                                      |
|:----------------------|:-------------------------------------------------------------------------|:------------------------------------------------------|
| **Visitor**           | Har bir element turi uchun `visitXxx` metodi bor interfeys               | `ItemVisitor<R>`                                      |
| **Concrete Visitor**  | Bitta amalning barcha turlar uchun implementatsiyasi                     | `TaxVisitor`, `ShippingVisitor`, `ReceiptVisitor`     |
| **Element**           | `accept(visitor)` metodi bor umumiy tur                                  | `Item` (`sealed interface`)                           |
| **Concrete Element**  | `accept` ichida o'ziga mos `visitXxx(this)`ni chaqiradi                  | `Book`, `Electronics`, `Food`                         |
| **Object Structure**  | Elementlar to'plami, visitor'ni hammasidan o'tkazadi                     | `Cart`                                                |
| **Client**            | Visitor yaratib, strukturaga beradi                                      | `Main.kt`                                             |

---

## 4. Misol: shop

### 4.1. Topshiriq

> Internet-do'kon savati uchun hisob-kitob tizimini yarating. Mahsulot klasslarini o'zgartirmasdan ularga
> yangi amallar qo'shish imkoni bo'lsin.
>
> - Mahsulotlar: `Book` (muallif), `Electronics` (og'irlik, kafolat), `Food` (saqlash muddati).
> - `ItemVisitor<R>`: `visitBook`, `visitElectronics`, `visitFood` metodlari.
> - `TaxVisitor`: QQS 12%. Kitoblar QQSdan ozod (misol uchun).
> - `ShippingVisitor`: kitob uchun 10 000. Elektronika uchun 20 000 + har kg uchun 5 000. Tez buziladigan
>   oziq-ovqat (≤ 3 kun) uchun 25 000, qolganlari uchun 12 000.
> - `ReceiptVisitor`: har bir mahsulot uchun chek satri.
> - `Cart`: mahsulotlarni saqlaydi va visitor'ni barchasidan o'tkazadi.
> - `main`da chek, jami QQS, yetkazib berish va umumiy summani chiqaring.

### 4.2. Fayllar va rollar

| Fayl                                                             | Rol                   | Vazifasi                                                      |
|:-----------------------------------------------------------------|:----------------------|:--------------------------------------------------------------|
| [`items/Item.kt`](shop/items/Item.kt)                            | **Element**           | `sealed interface`: `name`, `price`, `accept(visitor)`        |
| [`items/Book.kt`](shop/items/Book.kt)                            | **Concrete Element**  | `accept` → `visitor.visitBook(this)`                          |
| [`items/Electronics.kt`](shop/items/Electronics.kt)              | **Concrete Element**  | `accept` → `visitor.visitElectronics(this)`                   |
| [`items/Food.kt`](shop/items/Food.kt)                            | **Concrete Element**  | `accept` → `visitor.visitFood(this)`, `isPerishable` xossasi  |
| [`visitors/ItemVisitor.kt`](shop/visitors/ItemVisitor.kt)        | **Visitor**           | Generik interfeys: har bir tur uchun `visitXxx(): R`          |
| [`visitors/TaxVisitor.kt`](shop/visitors/TaxVisitor.kt)          | **Concrete Visitor**  | `ItemVisitor<Long>`: QQS summasi                              |
| [`visitors/ShippingVisitor.kt`](shop/visitors/ShippingVisitor.kt) | **Concrete Visitor** | `ItemVisitor<Long>`: yetkazib berish narxi                    |
| [`visitors/ReceiptVisitor.kt`](shop/visitors/ReceiptVisitor.kt)  | **Concrete Visitor**  | `ItemVisitor<String>`: chek satri                             |
| [`Cart.kt`](shop/Cart.kt)                                        | **Object Structure**  | Mahsulotlar ro'yxati, `subtotal`, `accept(visitor): List<R>`  |
| [`Money.kt`](shop/Money.kt)                                      | Yordamchi             | `Long.toSom()`                                                |
| [`Main.kt`](shop/Main.kt)                                        | **Client**            | Savatni to'ldiradi va uchta visitor'ni ishlatadi              |

### 4.3. Klass diagrammasi

![Visitor: klass diagrammasi](../../../assets/behavioral/visitor-shop-class.png)

Chap tomonda **elementlar** ierarxiyasi (`Item` va uning turlari), o'ng tomonda **amallar** ierarxiyasi
(`ItemVisitor` va uning turlari). Ular bir-biriga faqat `accept(visitor)` / `visitXxx(item)` metodlari orqali bog'langan.

### 4.4. Kod tahlili

**`Item.kt`**: `accept` **generik**. Visitor qaysi turdagi natija qaytarsa (`Long`, `String`...), `accept` ham shuni qaytaradi:

```kotlin
sealed interface Item {
    val name: String
    val price: Long
    fun <R> accept(visitor: ItemVisitor<R>): R
}
```

**`Book.kt`**: har bir element o'ziga mos metodni chaqiradi. Shu bitta qator Visitor'ning yuragi:

```kotlin
data class Book(
    override val name: String,
    override val price: Long,
    val author: String,
) : Item {
    override fun <R> accept(visitor: ItemVisitor<R>): R = visitor.visitBook(this)
}
```

**`ItemVisitor.kt`**: har bir tur uchun alohida metod:

```kotlin
interface ItemVisitor<R> {
    fun visitBook(book: Book): R
    fun visitElectronics(electronics: Electronics): R
    fun visitFood(food: Food): R
}
```

**`TaxVisitor.kt`** va **`ShippingVisitor.kt`**: amal mantig'i bir joyda. `visitFood(food: Food)` ichida
`food.isPerishable` kabi **faqat `Food`da bor** xossalarga cast'siz murojaat qilish mumkin:

```kotlin
class TaxVisitor : ItemVisitor<Long> {
    override fun visitBook(book: Book): Long = 0
    override fun visitElectronics(electronics: Electronics): Long = electronics.price * VAT_PERCENT / 100
    override fun visitFood(food: Food): Long = food.price * VAT_PERCENT / 100
    ...
}

class ShippingVisitor : ItemVisitor<Long> {
    override fun visitBook(book: Book): Long = 10_000
    override fun visitElectronics(electronics: Electronics): Long =
        20_000 + (electronics.weightKg * 5_000).roundToLong()
    override fun visitFood(food: Food): Long = if (food.isPerishable) 25_000 else 12_000
}
```

**`Cart.kt`**: visitor'ni barcha mahsulotlardan o'tkazadi va natijalar ro'yxatini qaytaradi:

```kotlin
fun <R> accept(visitor: ItemVisitor<R>): List<R> = items.map { it.accept(visitor) }
```

**`Main.kt`**: bitta savat, uchta har xil amal. Mahsulot klasslariga tegilmagan:

```kotlin
cart.accept(ReceiptVisitor()).forEach(::println)

val tax = cart.accept(TaxVisitor()).sum()
val shipping = cart.accept(ShippingVisitor()).sum()
```

### 4.5. Qanday ishlaydi

![Visitor: ketma-ketlik diagrammasi](../../../assets/behavioral/visitor-shop-sequence.png)

`cart.accept(TaxVisitor())` chaqirilganda:

1. `Cart` har bir mahsulotning `accept(visitor)` metodini chaqiradi.
2. `Electronics.accept` ichida `visitor.visitElectronics(this)` chaqiriladi. `this` endi aniq `Electronics` turida.
3. `TaxVisitor.visitElectronics` `2 900 000 × 12% = 348 000` qaytaradi.
4. Natijalar ro'yxatga yig'iladi, `Main` ularni `sum()` qiladi.

Savat bo'yicha hisob:

| Mahsulot          | Narx         | `TaxVisitor`        | `ShippingVisitor`              |
|:------------------|-------------:|--------------------:|-------------------------------:|
| Clean Code (kitob) | 180 000     | 0                   | 10 000                         |
| AirPods Pro, 0.3 kg | 2 900 000  | 348 000             | 20 000 + 1 500 = 21 500        |
| Qatiq, 3 kun      | 12 000       | 1 440               | 25 000 (tez buziladi)          |
| Monitor 27", 6 kg | 3 500 000    | 420 000             | 20 000 + 30 000 = 50 000       |
| **Jami**          | **6 592 000** | **769 440**        | **106 500**                    |

### 4.6. Natija

`behavioral.visitor.shop.MainKt` ishga tushirilganda (haqiqiy natija):

```
Kitob       | Clean Code (Robert C. Martin)       180 000 so'm
Elektronika | AirPods Pro, kafolat 12 oy          2 900 000 so'm
Oziq-ovqat  | Qatiq, 3 kun saqlanadi              12 000 so'm
Elektronika | Monitor 27", kafolat 24 oy          3 500 000 so'm
--------------------------------------------------------------
Mahsulotlar:                                      6 592 000 so'm
QQS (12%):                                        769 440 so'm
Yetkazib berish:                                  106 500 so'm
Jami:                                             7 467 940 so'm
```

### 4.7. Yangi amal qo'shish qanchalik oson?

Masalan, ombor uchun "og'irlik hisoboti" kerak bo'ldi. Bitta yangi klass yetarli, `Book`, `Electronics`,
`Food` va `Cart` o'zgarmaydi:

```kotlin
class WeightVisitor : ItemVisitor<Double> {
    override fun visitBook(book: Book) = 0.5
    override fun visitElectronics(electronics: Electronics) = electronics.weightKg
    override fun visitFood(food: Food) = 1.0
}

val totalKg = cart.accept(WeightVisitor()).sum()
```

---

## 5. Double dispatch: `accept()` nima uchun kerak?

Nega to'g'ridan-to'g'ri `visitor.visit(item)` deb yozib, uchta overload qilib qo'ymaymiz?

```kotlin
fun visit(book: Book): Long
fun visit(electronics: Electronics): Long
fun visit(food: Food): Long

val item: Item = Book("Clean Code", 180_000, author = "Robert C. Martin")
visitor.visit(item)
```

Kotlin (va Java)da **overload kompilyatsiya vaqtida** tanlanadi, o'zgaruvchining e'lon qilingan turiga
qarab. `item`ning turi `Item`, shuning uchun kompilyator `visit(Item)`ni qidiradi va topa olmaydi.
Obyektning **haqiqiy** turi (`Book`) faqat runtime'da ma'lum bo'ladi.

Visitor buni ikki marta virtual chaqiruv bilan hal qiladi (**double dispatch**):

1. `item.accept(visitor)`: runtime `item`ning haqiqiy turini tanlaydi (`Book.accept`).
2. `Book.accept` ichida `visitor.visitBook(this)`: runtime visitor'ning haqiqiy turini tanlaydi (`TaxVisitor.visitBook`).

Natijada kerakli metod **ikki tur kombinatsiyasi** (element × visitor) bo'yicha topiladi.

## 6. Kotlin'da: Visitor yoki `sealed` + `when`?

`Item` `sealed` bo'lgani uchun Kotlin'da xuddi shu amalni `when` bilan ham yozish mumkin:

```kotlin
fun tax(item: Item): Long = when (item) {
    is Book -> 0
    is Electronics -> item.price * 12 / 100
    is Food -> item.price * 12 / 100
}
```

`when` barcha turlarni qamrab olishi shart (**exhaustive**). Yangi `Toy` turi qo'shilsa, kompilyator har bir
`when`ni xato deb ko'rsatadi, xuddi Visitor interfeysiga yangi metod qo'shilgandagidek. Shuning uchun
Kotlin'da oddiy holatlarda `sealed` + `when` ko'pincha soddaroq.

Visitor baribir foydali bo'ladigan holatlar:

- element ierarxiyasi `sealed` emas yoki boshqa modulda/kutubxonada joylashgan;
- Java bilan birga ishlash kerak (Java'da `sealed` + pattern matching yangi imkoniyat);
- visitor o'zida **holat** yig'ishi kerak (masalan, daraxtni aylanib chiqib statistika to'plash);
- kutubxona/framework API'si: `java.nio.file.FileVisitor` (`Files.walkFileTree`), ASM'dagi `ClassVisitor`,
  `javax.lang.model.element.ElementVisitor`, Kotlin kompilyatoridagi IR visitor'lar.

## 7. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- Element turlari **barqaror**, ular ustidagi **amallar esa tez-tez qo'shiladi** (hisobotlar, eksport, validatsiya, soliq).
- Murakkab obyekt strukturasi (daraxt, AST, fayl tizimi) ustida turli tahlillarni bajarish kerak.
- Model klasslarini "begona" mantiqdan (formatlash, soliq, logistika) toza saqlash kerak.

**Kerak emas:**

- Element turlari tez-tez qo'shilib turadi. Har yangi tur **barcha** visitor'larni o'zgartirishni talab qiladi.
- Amallar 1–2 ta va ular oddiy. Modelning o'zidagi metod yoki `when` yetarli.

## 8. Afzalliklari va kamchiliklari

| Afzalliklari                                                      | Kamchiliklari                                                         |
|:------------------------------------------------------------------|:----------------------------------------------------------------------|
| Yangi amal = yangi klass (**Open/Closed** amallar bo'yicha)        | Yangi element turi = **barcha** visitor'larga yangi metod             |
| Bitta amalning butun mantig'i bir joyda (**Single Responsibility**) | Visitor elementning ichki ma'lumotlariga muhtoj, ularni ochiq qilishga to'g'ri kelishi mumkin |
| Cast'siz, turga xos xossalar bilan ishlash (`food.isPerishable`)  | Tushunish qiyinroq (double dispatch)                                  |
| Visitor holat yig'ishi mumkin (masalan, jami summa)               | Kichik loyihalarda ortiqcha murakkablik                               |

## 9. O'xshash patternlar bilan farqi

| Pattern                                             | Farqi                                                                                                     |
|:----------------------------------------------------|:----------------------------------------------------------------------------------------------------------|
| [**Composite**](../../structural/composite/README.md) | Composite **daraxt** quradi, Visitor esa shu daraxt ustida **amal** bajaradi. Ular ko'pincha birga ishlatiladi (fayl tizimi + hajm/qidiruv visitor'i) |
| [**Iterator**](../iterator/README.md)               | Iterator elementlarni **ketma-ket aylanib chiqadi**. Visitor har bir elementda **turiga mos amal** bajaradi |
| [**Strategy**](../strategy/README.md)               | Strategy bitta algoritmni almashtiradi va element turiga qaramaydi. Visitor esa element turiga qarab metod tanlaydi |
| [**Interpreter**](../interpret/README.md)           | Interpreter'da `interpret()` har bir ifoda klassining o'zida. Visitor bilan esa AST ustida turli amallar (hisoblash, chop etish, optimizatsiya) alohida yoziladi |

## 10. Ishga tushirish

**IntelliJ IDEA:** [`shop/Main.kt`](shop/Main.kt) faylini oching va `main` yonidagi yashil ▶ tugmasini bosing.

**Terminal:**

```bash
./gradlew runPattern -PmainClass=behavioral.visitor.shop.MainKt
```
