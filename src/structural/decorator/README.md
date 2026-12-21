# Decorator (O'rovchi)

> **Turkum:** Structural · **Misol:** [`decorator`](.): internet-do'kon buyurtmasiga qo'shimcha xizmat qo'shish

**Decorator** obyektni o'zgartirmasdan, uni **o'rab olib** (wrap) yangi xatti-harakat qo'shadi. Dekorator
asl obyekt bilan bir xil interfeysga ega. Shuning uchun dekoratorlarni zanjir qilib, xohlagan tartibda
bir-biriga ulash mumkin, mijoz kod esa farqni sezmaydi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: internet-do'kon buyurtmasi](#4-misol-internet-dokon-buyurtmasi)
5. [Qachon ishlatiladi / qachon kerak emas](#5-qachon-ishlatiladi--qachon-kerak-emas)
6. [Afzalliklari va kamchiliklari](#6-afzalliklari-va-kamchiliklari)
7. [Kod bo'yicha eslatmalar](#7-kod-boyicha-eslatmalar)
8. [O'xshash patternlar bilan farqi](#8-oxshash-patternlar-bilan-farqi)
9. [Ishga tushirish](#9-ishga-tushirish)
10. [Qisqacha xulosa](#10-qisqacha-xulosa)

---

## 1. Muammo

**Nega oddiy meros (inheritance) yetmaydi?**

Xizmatlarni meros orqali qo'shsak, har bir kombinatsiya uchun alohida klass kerak bo'ladi:

```
BasicOrder
GiftWrapOrder
ExpressOrder
GiftWrapExpressOrder
GiftWrapExpressInsuranceOrder   <- yangi xizmat qo'shilsa, klasslar soni ko'payib ketadi
...
```

`N` ta xizmat bo'lsa, kombinatsiyalar soni `2^N` gacha yetadi. Bundan tashqari, meros **kompilyatsiya
vaqtida** belgilanadi: dastur ishlab turganda buyurtmaga xizmat qo'shib bo'lmaydi.

## 2. Yechim g'oyasi

**Decorator** obyektni **o'rab oladi** (wrap) va unga yangi xatti-harakat qo'shadi. Bunda asl klass
o'zgarmaydi.

Asosiy qoida:

> Dekorator **o'zi ham `Order`**, va **ichida boshqa `Order`ni saqlaydi**.

Shuning uchun dekoratorlarni xohlagancha va xohlagan tartibda bir-biriga o'rash mumkin.
Mijoz kod esa (masalan `main`) qaysi biri bilan ishlayotganini bilmaydi, chunki hammasi `Order`.

> **Hayotiy o'xshatish: matryoshka.** Har bir qo'g'irchoq ichida boshqasi bor, tashqi ko'rinishi esa bir
> xil. Yoki sovg'a: qutini qog'ozga o'raysiz, ustidan lenta bog'laysiz. Ichidagi narsa o'zgarmaydi, lekin
> har bir qatlam o'z "qo'shimchasini" beradi.

## 3. Tuzilma

| Rol                    | Vazifasi                                                                          | Loyihadagi klass                                  |
|:-----------------------|:----------------------------------------------------------------------------------|:--------------------------------------------------|
| **Component**          | Umumiy shartnoma. Asl obyekt ham, dekoratorlar ham shuni amalga oshiradi          | `Order`                                           |
| **Concrete Component** | Asosiy obyekt, zanjirning eng ichki "yadrosi"                                     | `BasicOrder`                                      |
| **Base Decorator**     | Component'ni implement qiladi, ichida boshqa Component'ni saqlaydi va chaqiruvni unga uzatadi | `OrderDecorator`                      |
| **Concrete Decorator** | Ichki obyekt natijasiga o'z qismini qo'shadi                                      | `GiftWrapDecorator`, `ExpressDeliveryDecorator`   |
| **Client**             | Faqat Component interfeysi bilan ishlaydi                                         | `Main.kt`                                         |

## 4. Misol: internet-do'kon buyurtmasi

### 4.1. Topshiriq

> Internet-do'konda oddiy buyurtmaga qo'shimcha xizmatlarni qo'shish imkonini beruvchi dastur yarating.
> Masalan, sovg'a sifatida qadoqlash yoki tezkor yetkazib berish.
>
> - `Order` nomli interfeys yarating. Unda `getDescription()` va `getPrice()` metodlari bo'lsin.
> - `BasicOrder` klassini yarating. U oddiy buyurtmani ifodalaydi.
> - `OrderDecorator` nomli bazaviy dekorator klassini yarating.
> - Ikkita dekorator yarating:
>   - `GiftWrapDecorator`: buyurtmaga sovg'a qadoqlash xizmatini qo'shadi.
>   - `ExpressDeliveryDecorator`: buyurtmaga tezkor yetkazib berish xizmatini qo'shadi.

### 4.2. Fayllar va rollar

| Fayl                                                        | Pattern'dagi roli         | Vazifasi                                                       |
|:------------------------------------------------------------|:--------------------------|:---------------------------------------------------------------|
| [`Order.kt`](Order.kt)                                      | **Component** (interfeys) | Barcha buyurtmalar uchun umumiy shartnoma: `getDescription()`, `getPrice()` |
| [`BasicOrder.kt`](BasicOrder.kt)                            | **Concrete Component**    | Oddiy buyurtma. Tavsif: `"Basic order description"`, narx: `10.0` |
| [`OrderDecorator.kt`](OrderDecorator.kt)                    | **Base Decorator**        | `abstract` klass. `Order`ni implement qiladi va ichida boshqa `Order`ni saqlaydi. Chaqiruvlarni shunchaki ichki obyektga uzatadi |
| [`GiftWrapDecorator.kt`](GiftWrapDecorator.kt)              | **Concrete Decorator**    | Tavsifga `", Gift Wrapped"` qo'shadi, narxga `+5.0` qo'shadi   |
| [`ExpressDeliveryDecorator.kt`](ExpressDeliveryDecorator.kt) | **Concrete Decorator**   | Tavsifga `", Express Delivery"` qo'shadi, narxga `+10.0` qo'shadi |
| [`Main.kt`](Main.kt)                                        | **Client**                | Buyurtmani yaratadi va uni ketma-ket dekoratorlar bilan o'raydi |

### 4.3. Klass diagrammasi

![Decorator — klass diagrammasi](../../../assets/structural/decorator-class.png)

*Yashil: bazaviy dekorator, ko'k: umumiy interfeys, oq: konkret klasslar.*

E'tibor bering: `OrderDecorator` dan `Order` ga ikkita bog'lanish bor:

- **implements** (punktir chiziq, uchburchak uchli): dekorator o'zi ham `Order`;
- **has-a** (romb uchli chiziq, "o'rab oladi"): dekorator ichida boshqa `Order` saqlanadi.

Pattern'ning butun kuchi shu ikkita bog'lanishning birga ishlashida.

### 4.4. Kod tahlili

**`Order.kt`**: hamma narsa shu interfeys orqali ishlaydi.

```kotlin
interface Order {
    fun getDescription(): String
    fun getPrice(): Double
}
```

**`BasicOrder.kt`**: zanjirning eng ichki qismi, ya'ni boshqa hech narsani o'ramaydigan "yadro".

```kotlin
class BasicOrder : Order {
    override fun getDescription(): String = "Basic order description"
    override fun getPrice(): Double = 10.0
}
```

**`OrderDecorator.kt`**: bazaviy dekorator. Hech narsa qo'shmaydi, faqat ichki `order`ga uzatadi
(delegation). Uning vazifasi: konkret dekoratorlarni har safar bir xil "uzatish" kodini yozishdan
qutqarish. `abstract` bo'lgani uchun undan to'g'ridan-to'g'ri obyekt yaratib bo'lmaydi.

```kotlin
abstract class OrderDecorator(private val order: Order) : Order {
    override fun getDescription(): String = order.getDescription()
    override fun getPrice(): Double = order.getPrice()
}
```

**`GiftWrapDecorator.kt`** va **`ExpressDeliveryDecorator.kt`**: avval `super` orqali ichki
buyurtmaning natijasini oladi, keyin unga o'z qismini qo'shadi.

```kotlin
class GiftWrapDecorator(private val order: Order) : OrderDecorator(order) {
    override fun getDescription(): String = super.getDescription() + ", Gift Wrapped"
    override fun getPrice(): Double = super.getPrice() + 5.0
}

class ExpressDeliveryDecorator(private val order: Order) : OrderDecorator(order) {
    override fun getDescription(): String = super.getDescription() + ", Express Delivery"
    override fun getPrice(): Double = super.getPrice() + 10.0
}
```

> Yuqoridagi parchalar o'qish oson bo'lishi uchun qisqartirilgan (expression body, ortiqcha probellarsiz).
> Asl fayllarda xuddi shu mantiq `{ return ... }` ko'rinishida yozilgan.

**`Main.kt`**: obyektlar bosqichma-bosqich o'raladi:

```kotlin
val basicOrder: Order = BasicOrder()
val giftWrappedOrder: Order = GiftWrapDecorator(basicOrder)
val expressDeliveryOrder: Order = ExpressDeliveryDecorator(giftWrappedOrder)
```

Uchala o'zgaruvchining turi ham `Order`. Mijoz kod uchun oddiy buyurtma bilan ikki marta
"bezatilgan" buyurtma o'rtasida farq yo'q.

### 4.5. Qanday ishlaydi

Xotirada obyektlar shunday joylashgan:

```
ExpressDeliveryDecorator
 └── order = GiftWrapDecorator
              └── order = BasicOrder
```

`expressDeliveryOrder.getPrice()` chaqirilganda:

![Decorator — getPrice() chaqiruvlar ketma-ketligi](../../../assets/structural/decorator-sequence.png)

*Chaqiruv tashqi qatlamdan ichkariga tushadi, natija esa qaytishda har bir qatlamda yig'iladi.*

1. `ExpressDeliveryDecorator.getPrice()` avval `super.getPrice()` ni chaqiradi.
2. `OrderDecorator.getPrice()` ichki `order` ga, ya'ni `GiftWrapDecorator` ga murojaat qiladi.
3. `GiftWrapDecorator` ham shunday qiladi va `BasicOrder` gacha yetib boradi.
4. `BasicOrder` `10.0` qaytaradi.
5. Natija orqaga qaytayotganda har bir qatlam o'z qismini qo'shadi: `10 + 5 = 15`, keyin `15 + 10 = 25`.

`getDescription()` ham xuddi shu yo'l bilan ishlaydi, faqat sonlar o'rniga satrlar qo'shiladi.

### 4.6. Natija

`structural.decorator.MainKt` ishga tushirilganda (haqiqiy natija):

```
Basic Order: Basic order description, Price: 10.0
Gift Wrapped Order: Basic order description, Gift Wrapped, Price: 15.0
Express Delivery Order: Basic order description, Gift Wrapped, Express Delivery, Price: 25.0
```

### 4.7. Talablar bo'yicha tekshiruv

| Talab                                                  | Holati | Qayerda                       |
|:-------------------------------------------------------|:------:|:------------------------------|
| `Order` interfeysi, `getDescription()` va `getPrice()` | ✅     | `Order.kt`                    |
| `BasicOrder`: oddiy buyurtma                           | ✅     | `BasicOrder.kt`               |
| `OrderDecorator`: bazaviy dekorator                    | ✅     | `OrderDecorator.kt`           |
| `GiftWrapDecorator`: sovg'a qadoqlash                  | ✅     | `GiftWrapDecorator.kt`        |
| `ExpressDeliveryDecorator`: tezkor yetkazib berish     | ✅     | `ExpressDeliveryDecorator.kt` |

## 5. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- Obyektga qo'shimcha imkoniyatlarni **runtime'da** va **kombinatsiya qilib** qo'shish kerak bo'lsa
  (buyurtma xizmatlari, matnga filtr, so'rovga log yoki kesh qo'shish).
- Meros bilan qilinsa, klasslar soni portlab ketadigan bo'lsa (`2^N` muammosi).
- Asl klassni o'zgartirib bo'lmasa (`final` klass, tashqi kutubxona), lekin unga xatti-harakat qo'shish kerak
  bo'lsa.
- Klassik misol: Java I/O, `BufferedReader(InputStreamReader(FileInputStream(file)))`. Har bir qatlam o'z
  imkoniyatini qo'shadi.

**Kerak emas:**

- Qo'shimcha faqat bitta va doimiy bo'lsa: oddiy meros yoki klassning o'zini o'zgartirish soddaroq.
- Interfeys juda katta bo'lsa va har bir dekorator o'nlab metodlarni uzatishi kerak bo'lsa (Kotlin'da buni
  `by` delegation yengillashtiradi, pastdagi eslatmaga qarang).
- Qatlamlar tartibi biznes uchun juda muhim va chalkash bo'lsa: tartibni bitta joyda boshqaradigan boshqa
  yechim (masalan Builder) aniqroq bo'ladi.

## 6. Afzalliklari va kamchiliklari

**Afzalliklari:**

- **Kombinatsiyalar erkin.** Faqat sovg'a, faqat tezkor yetkazish, ikkalasi birga, istalgan tartibda.
  Hammasi yangi klass yozmasdan amalga oshadi:

  ```kotlin
  ExpressDeliveryDecorator(BasicOrder())                    // faqat tezkor
  GiftWrapDecorator(ExpressDeliveryDecorator(BasicOrder())) // teskari tartibda
  GiftWrapDecorator(GiftWrapDecorator(BasicOrder()))        // ikki marta qadoqlash ham mumkin
  ```

- **Open/Closed Principle.** Yangi xizmat qo'shish uchun (masalan `InsuranceDecorator`) faqat bitta
  yangi klass yoziladi. `Order`, `BasicOrder` va boshqa dekoratorlar o'zgarmaydi.
- **Single Responsibility.** Har bir dekorator faqat bitta xizmat uchun javob beradi.
- **Runtime'da qo'shish.** Xizmatlar dastur ishlayotganda qo'shiladi, masalan foydalanuvchi checkbox
  belgilaganda.

**Kamchiliklari:**

- Dekoratorlar ko'p bo'lsa, zanjirni debug qilish qiyinlashadi, chunki obyekt ichma-ich joylashgan.
- O'rash tartibi `getDescription()` natijasiga ta'sir qiladi (matn tartibi o'zgaradi).
- Zanjir o'rtasidagi bitta dekoratorni olib tashlash oson emas.

## 7. Kod bo'yicha eslatmalar

Bular xato emas, kod to'g'ri ishlaydi. Faqat keyinchalik e'tibor berish mumkin bo'lgan joylar:

- `GiftWrapDecorator` va `ExpressDeliveryDecorator` konstruktorida `private val order` deb e'lon
  qilingan, lekin bu maydon klass ichida ishlatilmaydi (natija `super` orqali olinadi). Shuning uchun
  oddiy parametr `order: Order` (`val`siz) ham yetarli bo'lardi.
- `OrderDecorator.kt` da `abstract  class` so'zlari orasida ikkita probel bor, `OrderDecorator ( private`
  va `GiftWrapDecorator (private` da esa qavsdan oldin ortiqcha probel bor (faqat formatlash masalasi).
- Narx uchun `Double` ishlatilgan. O'quv misoli uchun bu normal holat. Haqiqiy pul hisob-kitobida
  yaxlitlash xatolari bo'lmasligi uchun odatda `BigDecimal` ishlatiladi (loyihadagi
  [`adapter/with_payment`](../adapter/with_payment) misolidagi kabi; u yerda ham bo'lish amalida
  aniqlikni (scale) to'g'ri berish kerak, [Adapter README](../adapter/README.md#10-kod-boyicha-eslatmalar)ga qarang).
- Kotlin'da bazaviy dekoratorni **class delegation** bilan yanada qisqa yozish mumkin. `by order`
  kompilyatorga "barcha metodlarni `order`ga uzat" deydi, interfeys kattalashsa ham uzatish kodi qo'lda
  yozilmaydi:

  ```kotlin
  abstract class OrderDecorator(order: Order) : Order by order
  ```

## 8. O'xshash patternlar bilan farqi

| Mezon                     | Decorator                                      | [Facade](../facade/README.md)                     |
|:--------------------------|:-----------------------------------------------|:--------------------------------------------------|
| **Maqsad**                | Obyektga **yangi xatti-harakat qo'shish**      | Murakkab tizimni **soddalashtirish**              |
| **Nechta obyekt bilan ishlaydi** | Bitta obyektni o'raydi                  | Bir nechta turli obyektni birlashtiradi           |
| **Interfeys**             | Asl obyekt bilan **bir xil** (`Order`)         | **Yangi**, soddaroq interfeys (`bookTravel()`)    |
| **Ichma-ich qo'llash**    | Ha, zanjir qilib o'rash mumkin                 | Yo'q, odatda bitta qatlam                         |
| **Mijoz nimani biladi**   | Faqat `Order` interfeysini                     | Faqat `TravelFacade` ni                           |
| **Loyihadagi misol**      | Buyurtma + sovg'a qadoqlash + tezkor yetkazish | Mehmonxona + reys + to'lov = sayohat              |

Loyihadagi boshqa structural patternlar bilan solishtirsak:

- [**Adapter**](../adapter/README.md): bitta obyektning interfeysini **boshqa interfeysga moslaydi**
  (`EmailClient` dan `NotificationService` ga).
- **Decorator**: interfeys **o'zgarmaydi**, faqat imkoniyat qo'shiladi.
- [**Facade**](../facade/README.md): bir nechta obyekt uchun **yangi, sodda** interfeys yaratadi.
- [**Composite**](../composite/README.md): u ham "o'zi ham komponent, ichida komponent saqlaydi" g'oyasiga
  qurilgan. Farqi: Composite **ko'p bola** saqlaydi va natijalarni yig'adi (papka hajmi), Decorator esa
  **bitta** obyektni o'rab, unga qo'shimcha qo'shadi.

## 9. Ishga tushirish

**IntelliJ IDEA:** [`Main.kt`](Main.kt) faylini oching va `main` funksiyasi yonidagi yashil ▶ tugmasini bosing.

**Terminal** (loyiha ildizidan):

```bash
./gradlew runPattern -PmainClass=structural.decorator.MainKt
```

Gradle loglarisiz, faqat dastur natijasini ko'rish uchun: `./gradlew -q --console=plain runPattern -PmainClass=structural.decorator.MainKt`.

## 10. Qisqacha xulosa

**Decorator**: "obyektni o'zgartirmasdan, uni o'rab, yangi imkoniyat qo'sh". Har bir dekorator ham
`Order`, ham ichida `Order` saqlaydi. Shuning uchun ular zanjir bo'lib ulanadi va narx/tavsif har bir
qatlamda yig'ilib boradi.
