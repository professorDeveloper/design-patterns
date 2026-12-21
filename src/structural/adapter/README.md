# Adapter (Moslashtiruvchi)

> **Turkum:** Structural · **Misollar:** [`with_payment`](with_payment), [`with_email`](with_email), [`with_database`](with_database)

**Adapter** bir-biriga mos kelmaydigan ikki interfeysni ulaydi. U mavjud klassni (tashqi kutubxona, SDK
yoki eski kod) o'zgartirmasdan, uni dastur kutayotgan interfeys ko'rinishiga keltiradi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: with_payment (so'm → Stripe sent)](#4-misol-with_payment-som--stripe-sent)
5. [Misol: with_email (Email, Telegram, SMS)](#5-misol-with_email-email-telegram-sms)
6. [Misol: with_database (class adapter)](#6-misol-with_database-class-adapter)
7. [Object adapter va class adapter](#7-object-adapter-va-class-adapter)
8. [Qachon ishlatiladi / qachon kerak emas](#8-qachon-ishlatiladi--qachon-kerak-emas)
9. [Afzalliklari va kamchiliklari](#9-afzalliklari-va-kamchiliklari)
10. [Kod bo'yicha eslatmalar](#10-kod-boyicha-eslatmalar)
11. [O'xshash patternlar bilan farqi](#11-oxshash-patternlar-bilan-farqi)
12. [Ishga tushirish](#12-ishga-tushirish)

---

## 1. Muammo

Dasturimiz to'lovni o'z interfeysi orqali qiladi: summa **so'mda** keladi. To'lov tizimi (Stripe) esa
butunlay boshqa metodni kutadi: summa **AQSh sentida** va `Long` turida.

```kotlin
interface PaymentProcessor {
    fun pay(amountInUzs: BigDecimal)
}

class StripeApi {
    fun makeTransaction(amountInCents: Long) { ... }
}
```

> Parcha qisqartirilgan: ikkala fayldan faqat metod imzolari olingan.

Ular bir-biriga to'g'ri kelmaydi va ikkalasini ham o'zgartirish yomon fikr:

- `StripeApi` tashqi kutubxona, uning kodini o'zgartira olmaymiz.
- Dasturni Stripe'ga moslab qayta yozsak, so'm → sent hisob-kitobi to'lov bo'ladigan **har bir joyda**
  takrorlanadi. Ertaga Payme yoki Click qo'shilsa, hamma joy yana o'zgaradi.

Xuddi shu muammo xabar yuborishda (email kutubxonasi `sendEmail(emailAddress, subject, body)` so'raydi,
dastur esa `send(recipient, message)` ni biladi) va eski kod bilan ishlashda ham uchraydi.

## 2. Yechim g'oyasi

Ikki tomon orasiga kichik **o'tkazgich klass** qo'yamiz. U dastur kutayotgan interfeysni (**Target**)
implement qiladi, ichkarida esa mavjud klassni (**Adaptee**) chaqiradi va ma'lumotni kerakli ko'rinishga
aylantiradi (so'm → sent, `recipient` → `emailAddress` + `subject`).

Natijada mijoz kod faqat o'z interfeysini biladi, tashqi kutubxona esa o'zgarishsiz qoladi.

> **Hayotiy o'xshatish: safar adapteri.** Chet elga borganingizda telefon zaryadlagichingiz vilkasi
> mehmonxona rozetkasiga to'g'ri kelmaydi. Zaryadlagichni ham, rozetkani ham o'zgartirmaysiz: o'rtaga
> kichik adapter qo'yasiz. Dasturdagi Adapter ham aynan shunday ishlaydi.

## 3. Tuzilma

| Rol         | Vazifasi                                                                  | Loyihadagi klass                                                     |
|:------------|:--------------------------------------------------------------------------|:---------------------------------------------------------------------|
| **Target**  | Mijoz kutayotgan interfeys                                                | `PaymentProcessor`, `NotificationService`, `Database`                |
| **Adaptee** | Mavjud, foydali, lekin interfeysi mos kelmaydigan klass                   | `StripeApi`, `EmailClient`, `TelegramClient`, `JavaApplication`      |
| **Adapter** | Target'ni implement qiladi va chaqiruvni Adaptee tiliga "tarjima" qiladi  | `StripePaymentAdapter`, `EmailAdapter`, `TelegramAdapter`, `DatabaseAdapter` |
| **Client**  | Faqat Target bilan ishlaydi, Adaptee haqida bilmaydi                      | `with_payment/Main.kt`, `NotificationManager`, `with_database/Main.kt` |

Adapter ikki xil yo'l bilan quriladi:

- **Object adapter**: adapter ichida adaptee **obyektini saqlaydi** (kompozitsiya). `with_payment` va
  `with_email` misollari shunday.
- **Class adapter**: adapter adaptee'dan **meros oladi**. `with_database` misoli shunday.

Farqlari [7-bo'limda](#7-object-adapter-va-class-adapter) batafsil solishtirilgan.

## 4. Misol: with_payment (so'm → Stripe sent)

### 4.1. Fayllar va rollar

| Fayl                                                              | Rol                         | Vazifasi                                                        |
|:------------------------------------------------------------------|:----------------------------|:----------------------------------------------------------------|
| [`PaymentProcessor.kt`](with_payment/PaymentProcessor.kt)         | **Target**                  | `pay(amountInUzs: BigDecimal)`: dastur so'mda to'laydi          |
| [`StripeApi.kt`](with_payment/StripeApi.kt)                       | **Adaptee**                 | `makeTransaction(amountInCents: Long)`: Stripe faqat sentni tushunadi |
| [`StripePaymentAdapter.kt`](with_payment/StripePaymentAdapter.kt) | **Adapter** (object adapter) | So'mni dollarga, dollarni sentga aylantiradi va `StripeApi` ni chaqiradi. Kurs konstruktorda beriladi (standart qiymat `12800`) |
| [`Main.kt`](with_payment/Main.kt)                                 | **Client**                  | `11910` kurs bilan adapter yaratadi va `23100` so'm to'laydi    |

### 4.2. Klass diagrammasi

![Adapter (with_payment) — klass diagrammasi](../../../assets/structural/adapter-payment-class.png)

*`StripePaymentAdapter` bir vaqtning o'zida `PaymentProcessor` (implements) va ichida `StripeApi` ni saqlaydi (has-a).*

Xuddi shu tuzilma IntelliJ IDEA UML ko'rinishida (avvalgi skrinshot, unda `exchangeRateToUsd` parametri
ko'rsatilmagan):

![Adapter (with_payment) — IntelliJ IDEA UML](../../../assets/structural/adapter-payment-intellij.png)

### 4.3. Kod tahlili

**`StripePaymentAdapter.kt`**: butun pattern shu klassda.

```kotlin
class StripePaymentAdapter(
    private val stripeApi: StripeApi,
    private val exchangeRateToUsd: BigDecimal = 12800.toBigDecimal()
) : PaymentProcessor {

    override fun pay(amountInUzs: BigDecimal) {
        val dollars = amountInUzs / exchangeRateToUsd
        val cents = (dollars * 100.toBigDecimal()).toLong()

        stripeApi.makeTransaction(cents)
    }
}
```

> Parcha asl fayldan, faqat ortiqcha bo'sh qatorlar olib tashlangan.

- `: PaymentProcessor`: adapter dastur kutayotgan interfeysni amalga oshiradi, shuning uchun uni
  `PaymentProcessor` kutilgan istalgan joyga berish mumkin.
- `private val stripeApi`: adaptee adapter **ichida saqlanadi** (object adapter). Tashqaridan uni ko'rib
  bo'lmaydi.
- `pay()` ichida **tarjima** bo'ladi: so'm → dollar → sent → `makeTransaction(Long)`.
- Kurs konstruktor parametri, standart qiymati bor. Testda yoki boshqa kurs bilan ishlatish oson.

**`Main.kt`**:

```kotlin
val stripeApi = StripeApi()

val paymentProcessor = StripePaymentAdapter(stripeApi, 11910.toBigDecimal())

paymentProcessor.pay(23100.toBigDecimal())
```

### 4.4. Qanday ishlaydi

![Adapter (with_payment) — pay() chaqiruvi](../../../assets/structural/adapter-payment-sequence.png)

*Adapter so'mni sentga aylantiradi va shundan keyingina Stripe'ni chaqiradi.*

1. `Main` adapterning `pay(23100)` metodini chaqiradi. U Stripe haqida hech narsa bilmaydi.
2. Adapter dollarni hisoblaydi: `23100 / 11910`. Kotlin'da `BigDecimal` uchun `/` operatori
   `divide(other, RoundingMode.HALF_EVEN)` ga teng va natija **bo'linuvchining aniqligida (scale)** qoladi.
   `23100` butun son (scale 0), shuning uchun `1.9395...` emas, **`2`** chiqadi.
3. Sentga o'tkaziladi: `2 × 100 = 200`.
4. `stripeApi.makeTransaction(200)` chaqiriladi.

> **Diqqat:** aniq hisobda `23100 / 11910 ≈ 1.94` dollar, ya'ni **194 sent** bo'lishi kerak edi. Dastur esa
> 200 sent yechadi (taxminan 3% ko'p). Pattern to'g'ri ishlayapti, lekin konvertatsiya formulasida
> yaxlitlash xatosi bor. Tuzatish yo'li [10-bo'limda](#10-kod-boyicha-eslatmalar).

### 4.5. Natija

`structural.adapter.with_payment.MainKt` ishga tushirilganda (haqiqiy natija):

```
Stripe orqali to'lov muvaffaqiyatli o'tdi: 200 sent
```

## 5. Misol: with_email (Email, Telegram, SMS)

Dastur xabarni bitta interfeys orqali yuboradi: `NotificationService.send(recipient, message)`.
Lekin tayyor klientlarning metodlari boshqacha:

- `EmailClient.sendEmail(emailAddress, subject, body)`: uchta parametr, `subject` ham kerak;
- `TelegramClient.sendTelegramMessage(chatId, text)`: boshqa nom, boshqa parametrlar.

SMS servisi esa o'zimizniki va interfeysni to'g'ridan-to'g'ri implement qiladi, unga adapter kerak emas.

### 5.1. Fayllar va rollar

| Fayl                                                                        | Rol                    | Vazifasi                                                           |
|:----------------------------------------------------------------------------|:-----------------------|:-------------------------------------------------------------------|
| [`services/NotificationService.kt`](with_email/services/NotificationService.kt) | **Target**         | `send(recipient, message)`                                         |
| [`client/EmailClient.kt`](with_email/client/EmailClient.kt)                 | **Adaptee**            | `sendEmail(emailAddress, subject, body)`                           |
| [`client/TelegramClient.kt`](with_email/client/TelegramClient.kt)           | **Adaptee**            | `sendTelegramMessage(chatId, text)`                                |
| [`adapters/EmailAdapter.kt`](with_email/adapters/EmailAdapter.kt)           | **Adapter**            | Yetishmayotgan `subject` ni (`"Notification"`) o'zi qo'shadi va `sendEmail()` ni chaqiradi |
| [`adapters/TelegramAdapter.kt`](with_email/adapters/TelegramAdapter.kt)     | **Adapter**            | Foydalanuvchini "qidiradi" (log) va `sendTelegramMessage()` ni chaqiradi |
| [`services/SmsNotificationService.kt`](with_email/services/SmsNotificationService.kt) | Target'ning oddiy implementatsiyasi | Adapter emas: interfeysni o'zi to'g'ridan-to'g'ri amalga oshiradi |
| [`manager/NotificationManager.kt`](with_email/manager/NotificationManager.kt) | **Client**           | Faqat `NotificationService` ni biladi, kanal qaysi ekanini bilmaydi |
| [`Main.kt`](with_email/Main.kt)                                             | Yig'uvchi              | Obyektlarni yaratadi, adapterlarni avval to'g'ridan-to'g'ri, keyin `NotificationManager` orqali ishlatadi |

### 5.2. Klass diagrammasi

![Adapter (with_email) — klass diagrammasi](../../../assets/structural/adapter-email-class.png)

*Yashil: adapterlar. `NotificationManager` faqat ko'k interfeysni ko'radi, o'ng tomondagi klientlar undan yashirin.*

### 5.3. Kod tahlili

**`EmailAdapter.kt`**: adapter faqat metod nomini almashtirmaydi, **yetishmayotgan ma'lumotni** ham
to'ldiradi (`subject`):

```kotlin
class EmailAdapter(
    private val emailClient: EmailClient,
) : NotificationService {
    override fun send(recipient: String, message: String) {
        val subject = "Notification"
        emailClient.sendEmail(recipient, subject, message)
    }
}
```

**`TelegramAdapter.kt`**: `recipient` ni `chatId` sifatida uzatadi. Haqiqiy loyihada aynan shu joyda
foydalanuvchi nomi bo'yicha `chatId` qidiriladi, `println` shunga ishora:

```kotlin
class TelegramAdapter(
    val telegramClient: TelegramClient
) : NotificationService {
    override fun send(recipient: String, message: String) {
        println("Finding Telegram user with recipient: $recipient")
        telegramClient.sendTelegramMessage(recipient, message)
    }
}
```

**`SmsNotificationService.kt`**: o'zimizning klass, interfeysga darhol mos, adapter shart emas:

```kotlin
class SmsNotificationService : NotificationService {
    override fun send(recipient: String, message: String) {
        println("Sending SMS to $recipient: $message")
    }
}
```

**`NotificationManager.kt`**: mijoz. Unga qaysi kanal berilganini bilmaydi va bilishi ham shart emas:

```kotlin
class NotificationManager(private val notificationService: NotificationService) {
    fun sendNotification(recipient: String, message: String) {
        notificationService.send(recipient, message)
    }
}
```

**`Main.kt`** (qisqartirilgan): bitta `NotificationManager` klassi uch xil kanal bilan ishlaydi:

```kotlin
val emailAdapter = EmailAdapter(emailClient)
val telegramAdapter = TelegramAdapter(telegramClient)
emailAdapter.send(recipient, message)
telegramAdapter.send(recipient, message)
val notificationManagerWithEmail = NotificationManager(emailAdapter)
val notificationManagerWithTelegram = NotificationManager(telegramAdapter)
val notificationManagerWithSms = NotificationManager(SmsNotificationService())
...
```

Yangi kanal (masalan WhatsApp) kerak bo'lsa, faqat `WhatsAppAdapter` yoziladi. `NotificationManager`
o'zgarmaydi.

### 5.4. Qanday ishlaydi

![Adapter (with_email) — Telegram orqali xabar yuborish](../../../assets/structural/adapter-email-sequence.png)

*`NotificationManager` oddiy `send()` ni chaqiradi, adapter uni Telegram klientining tiliga o'giradi.*

1. `Main` `notificationManagerWithTelegram.sendNotification("Azamov", message)` ni chaqiradi.
2. `NotificationManager` ichidagi `notificationService.send(...)` ni chaqiradi. Bu yerda u `TelegramAdapter`.
3. Adapter foydalanuvchini qidirayotgani haqida log chiqaradi.
4. Adapter `telegramClient.sendTelegramMessage(chatId = "Azamov", text = message)` ni chaqiradi.

### 5.5. Natija

`structural.adapter.with_email.MainKt` ishga tushirilganda (haqiqiy natija):

```
Sending email to Azamov with subjects: Notification and body: Hello, this is a notification message.
Finding Telegram user with recipient: Azamov
Sending Telegram message to Azamov: Hello, this is a notification message.
Sending email to Azamov with subjects: Notification and body: Hello, this is a notification message.
Finding Telegram user with recipient: Azamov
Sending Telegram message to Azamov: Hello, this is a notification message.
Sending SMS to Azamov: Hello, this is a notification message.
```

Birinchi uchta qator: adapterlar to'g'ridan-to'g'ri chaqirilgan. Keyingi to'rttasi: xuddi shu adapterlar
va SMS servisi `NotificationManager` orqali chaqirilgan. Natija bir xil, chunki mijoz uchun farqi yo'q.

## 6. Misol: with_database (class adapter)

Eski `JavaApplication` klassi obyektlarni xotirada saqlaydi, lekin metodlari o'zgacha nomlangan va hech
narsa qaytarmaydi (`insertObject`, `updateObject`, ...). Yangi kod esa `Database` interfeysini kutadi:
`insert/update/delete` amal bajarilganini `Boolean` bilan bildiradi, `get` esa topilgan obyektni qaytaradi.

### 6.1. Fayllar va rollar

| Fayl                                                          | Rol                        | Vazifasi                                                        |
|:--------------------------------------------------------------|:---------------------------|:----------------------------------------------------------------|
| [`Database.kt`](with_database/Database.kt)                    | **Target**                 | `insert`, `update`, `delete`: `Boolean`; `get`: `Any?`          |
| [`JavaApplication.kt`](with_database/JavaApplication.kt)      | **Adaptee** (`open` klass) | `storage` ro'yxati va `insertObject/updateObject/deleteObject/findObject` |
| [`DatabaseAdapter.kt`](with_database/DatabaseAdapter.kt)      | **Adapter** (class adapter) | `JavaApplication` dan meros oladi va `Database` ni implement qiladi |
| [`Main.kt`](with_database/Main.kt)                            | **Client**                 | Adapter bilan faqat `Database` turi orqali ishlaydi            |

### 6.2. Klass diagrammasi

![Adapter (with_database) — class adapter diagrammasi](../../../assets/structural/adapter-database-class.png)

*`DatabaseAdapter` ikki tomonga bog'langan: `Database` ni implement qiladi va `JavaApplication` dan meros oladi. Ichida adaptee maydoni yo'q.*

### 6.3. Kod tahlili

**`DatabaseAdapter.kt`**:

```kotlin
class DatabaseAdapter : JavaApplication(), Database {
    override fun insert(obj: Any): Boolean {
        insertObject(obj)
        return true
    }

    override fun update(obj: Any): Boolean {
        val existing = findObject(obj) ?: return false
        updateObject(existing, obj)
        return true
    }

    override fun delete(obj: Any): Boolean {
        findObject(obj) ?: return false
        deleteObject(obj)
        return true
    }

    override fun get(obj: Any): Any? {
        return findObject(obj)
    }
}
```

- `: JavaApplication(), Database`: bitta qatorda **meros** (adaptee) va **implements** (target).
- Adaptee maydoni yo'q: `insertObject(obj)` aslida `this.insertObject(obj)`, chunki metod meros bilan kelgan.
- Adapter faqat nom almashtirmaydi, **semantikani ham moslaydi**: eski metodlar hech narsa qaytarmaydi,
  yangi interfeys esa `Boolean` kutadi. Shuning uchun `update` va `delete` avval `findObject` bilan
  obyekt borligini tekshiradi. `?: return false` (Elvis operatori) obyekt topilmasa metoddan darhol chiqadi.
- Kotlin'da klasslar standart holatda `final`. Class adapter ishlashi uchun `JavaApplication` **`open`**
  bo'lishi shart.

**`Main.kt`**: o'zgaruvchi turi `Database`, shuning uchun mijoz faqat Target metodlarini ko'radi:

```kotlin
val database: Database = DatabaseAdapter()

println("insert: ${database.insert("user:1")}")
println("get: ${database.get("user:1")}")
println("update: ${database.update("user:1")}")
println("delete: ${database.delete("user:1")}")
println("delete again: ${database.delete("user:1")}")
```

### 6.4. Qanday ishlaydi

1. `insert("user:1")`: `insertObject` obyektni saqlaydi va log chiqaradi, adapter `true` qaytaradi.
2. `get("user:1")`: `findObject` obyektni topadi va qaytaradi.
3. `update("user:1")`: obyekt topildi, `updateObject` chaqirildi, natija `true`.
4. `delete("user:1")`: obyekt topildi, `deleteObject` chaqirildi, natija `true`.
5. Yana `delete("user:1")`: `findObject` `null` qaytaradi, `?: return false` ishlaydi. `deleteObject`
   umuman chaqirilmaydi, shuning uchun log ham chiqmaydi. Natija `false`.

### 6.5. Natija

`structural.adapter.with_database.MainKt` ishga tushirilganda (haqiqiy natija):

```
JavaApplication: object saved -> user:1
insert: true
get: user:1
JavaApplication: object updated -> user:1
update: true
JavaApplication: object deleted -> user:1
delete: true
delete again: false
```

## 7. Object adapter va class adapter

| Mezon                                | Object adapter (`with_payment`, `with_email`)          | Class adapter (`with_database`)                       |
|:-------------------------------------|:-------------------------------------------------------|:------------------------------------------------------|
| **Bog'lanish**                       | Kompozitsiya: ichida adaptee obyekti (`private val stripeApi`) | Meros: `DatabaseAdapter : JavaApplication(), Database` |
| **Adaptee qanday bo'lishi kerak**    | Istalgan klass, hatto `final` bo'lsa ham               | Faqat `open` klass (Kotlin'da standart holatda klasslar `final`) |
| **Nechta adaptee**                   | Bir nechtasini o'rashi mumkin, adaptee'ning istalgan subklassi bilan ishlaydi | Faqat bitta aniq klass (Kotlin/Java'da klasslar uchun ko'p meros yo'q) |
| **Adaptee metodlari tashqariga chiqadimi** | Yo'q, faqat Target metodlari ko'rinadi            | Ha: `insertObject()` va boshqalar `DatabaseAdapter` da ham `public` bo'lib qoladi |
| **Adaptee xatti-harakatini o'zgartirish** | Faqat o'rab, oldidan/keyin kod qo'shish           | `open` metodlarni `override` qilish ham mumkin        |
| **Test**                             | Adaptee'ni konstruktor orqali mock bilan almashtirish oson | Qiyinroq: adaptee meros bilan "qotib qolgan"     |
| **Kotlin'da qachon**                 | **Ko'p hollarda shu tanlanadi** ("composition over inheritance") | Adaptee o'zimizniki, `open` va bitta bo'lsa     |

## 8. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- Tashqi kutubxona yoki SDK (Stripe, Telegram, email) interfeysi sizning domen interfeysingizga mos kelmasa.
- Eski (legacy) kodni o'zgartirmasdan yangi interfeys ortiga yashirish kerak bo'lsa (`JavaApplication`).
- Bir nechta provayderni bitta interfeys orqali almashtiriladigan qilish uchun (Email / Telegram / SMS).
- Android'dagi `RecyclerView.Adapter` ham shu g'oyaga yaqin: ma'lumotlar ro'yxatini `RecyclerView`
  kutayotgan ko'rinishga (ViewHolder'larga) moslaydi.

**Kerak emas:**

- Ikkala tomon ham sizniki bo'lsa va interfeysni shunchaki to'g'rilab qo'yish mumkin bo'lsa.
- Adapter ichida biznes-mantiq ko'payib ketsa: demak u endi "tarjimon" emas, alohida servis bo'lib qolgan.

## 9. Afzalliklari va kamchiliklari

| Afzalliklari                                                                     | Kamchiliklari                                                         |
|:---------------------------------------------------------------------------------|:----------------------------------------------------------------------|
| **Single Responsibility**: konvertatsiya (so'm → sent) bitta joyda               | Qo'shimcha klass va qatlam paydo bo'ladi                              |
| **Open/Closed**: yangi provayder uchun yangi adapter yetarli, mijoz o'zgarmaydi  | Har bir chaqiruv bitta qadam uzunroq yo'l bosadi                      |
| Mijoz tashqi kutubxonaga bog'lanmaydi, provayderni almashtirish oson            | Konvertatsiya xatolari adapter ichida yashirinib qolishi mumkin (`with_payment` dagi yaxlitlash kabi) |
| Eski yoki tashqi kodni o'zgartirmasdan qayta ishlatish                           | Class adapter adaptee'ning `public` metodlarini ham ochib qo'yadi     |

## 10. Kod bo'yicha eslatmalar

Misollar ishlaydi va pattern to'g'ri qo'llangan. Quyidagilar keyinchalik e'tibor berish mumkin bo'lgan joylar:

- **`with_payment`: yaxlitlash xatosi.** `amountInUzs / exchangeRateToUsd` natijasi bo'linuvchining
  aniqligida qoladi, shuning uchun so'mda butun summa berilsa, dollar ham butun songacha yaxlitlanadi
  (`23100 / 11910 → 2`, natijada 194 o'rniga 200 sent). Taklif: avval 100 ga ko'paytirib, keyin aniq
  `RoundingMode` bilan bo'lish (bu holda natija `194`):

  ```kotlin
  val cents = (amountInUzs * 100.toBigDecimal())
      .divide(exchangeRateToUsd, 0, RoundingMode.HALF_UP)
      .toLong()
  ```

- **`with_payment/Main.kt`**: `val paymentProcessor = StripePaymentAdapter(...)` turi
  `StripePaymentAdapter` bo'lib chiqadi. `val paymentProcessor: PaymentProcessor = ...` deb yozilsa,
  mijoz faqat Target'ga bog'langani kodda ham ko'rinadi (`with_database/Main.kt` dagi kabi).
- **`TelegramAdapter`**: `val telegramClient` `public` (`EmailAdapter` da esa `private val`). Adaptee
  tashqariga ochilib qolmasligi uchun `private val` yaxshiroq.
- **`with_email`**: `recipient` email manzil sifatida ham, `chatId` sifatida ham to'g'ridan-to'g'ri
  uzatiladi. O'quv misoli uchun bu normal. Haqiqiy adapterda `recipient` bo'yicha email yoki `chatId`
  qidiriladi.
- `EmailClient` chiqishidagi `with subjects:` so'zida ortiqcha `s` bor; `SmsNotificationService  :`
  da ikkita probel (faqat formatlash).
- **`with_database`: `update(obj)`.** `Database` interfeysi faqat bitta obyekt beradi, shuning uchun
  adapter obyektni faqat unga **teng** (`==`) obyekt bilan almashtira oladi. Natijada
  `"object updated -> user:1"` chiqadi, lekin aslida hech narsa o'zgarmaydi. Mazmunli yangilash uchun
  Target'ning o'zida kalit kerak (masalan `update(id, obj)`). Bu adapterning emas, interfeys dizaynining
  cheklovi.

## 11. O'xshash patternlar bilan farqi

| Pattern                                   | O'xshashligi                                | Farqi                                                                                      |
|:------------------------------------------|:--------------------------------------------|:-------------------------------------------------------------------------------------------|
| [**Decorator**](../decorator/README.md)   | Ikkalasi ham bitta obyektni o'raydi          | Decorator interfeysni **o'zgartirmaydi**, imkoniyat qo'shadi. Adapter interfeysni **boshqasiga aylantiradi** |
| [**Facade**](../facade/README.md)         | Ikkalasi ham murakkablikni yashiradi         | Facade **bir nechta** obyekt uchun **yangi**, sodda interfeys o'ylab topadi. Adapter **bitta** obyektni **mavjud** interfeysga moslaydi |
| [**Bridge**](../bridge/README.md)         | Ikkalasida ham "interfeys + uning ortidagi implementatsiya" | Bridge **oldindan**, loyihalash bosqichida quriladi. Adapter **keyin**, mos kelmaydigan kodni ulash uchun qo'shiladi. Loyihada ikkalasi birga ishlatilgan: `bridge/device_example` dagi `XiaomiDeviceAdaptor` |
| **Proxy**                                 | O'rovchi klass, chaqiruvni ichki obyektga uzatadi | Proxy interfeysni o'zgartirmaydi, faqat kirishni nazorat qiladi (kesh, ruxsat, lazy yuklash) |

## 12. Ishga tushirish

**IntelliJ IDEA:** quyidagi fayllardan birini oching va `main` funksiyasi yonidagi yashil ▶ tugmasini bosing:

```
src/structural/adapter/with_payment/Main.kt
src/structural/adapter/with_email/Main.kt
src/structural/adapter/with_database/Main.kt
```

**Terminal** (loyiha ildizidan):

```bash
./gradlew runPattern -PmainClass=structural.adapter.with_payment.MainKt
./gradlew runPattern -PmainClass=structural.adapter.with_email.MainKt
./gradlew runPattern -PmainClass=structural.adapter.with_database.MainKt
```

Gradle loglarisiz faqat dastur natijasini ko'rish uchun `-q --console=plain` qo'shing:
`./gradlew -q --console=plain runPattern -PmainClass=structural.adapter.with_payment.MainKt`.
