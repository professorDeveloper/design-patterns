# Builder (Quruvchi)

> **Turkum:** Creational · **Misollar:** `builder` (Website + Director), [`builder_http`](../builder_http/README.md) (NiceHttpClient)

**Builder** murakkab obyektni **bosqichma-bosqich** yig'ish jarayonini obyektning o'zidan ajratadi.
Natijada bir xil qurish jarayoni bilan turli ko'rinishdagi obyektlarni olish mumkin bo'ladi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: `builder` (Website + Director)](#4-misol-builder-website--director)
5. [Misol: `builder_http` (NiceHttpClient), qisqacha](#5-misol-builder_http-nicehttpclient-qisqacha)
6. [Ikki yondashuv: Director va fluent builder](#6-ikki-yondashuv-director-va-fluent-builder)
7. [Qachon ishlatiladi / qachon kerak emas](#7-qachon-ishlatiladi--qachon-kerak-emas)
8. [Afzalliklari va kamchiliklari](#8-afzalliklari-va-kamchiliklari)
9. [Kod bo'yicha eslatmalar](#9-kod-boyicha-eslatmalar)
10. [O'xshash patternlar bilan farqi](#10-oxshash-patternlar-bilan-farqi)
11. [Ishga tushirish](#11-ishga-tushirish)

---

## 1. Muammo

Obyektning maydonlari ko'p bo'lsa, konstruktor tezda o'qib bo'lmaydigan holga keladi. Loyihadagi
`NiceHttpClient` konstruktorida **10 ta** parametr bor:

```kotlin
class NiceHttpClient private constructor(
    private val baseUrl: String,
    private val cookie: Map<String, String>,
    private val headers: Map<String, String>,
    private val readTimeout: Long,
    private val writeTimeout: Long,
    private val cacheControl: CacheControl,
    private val connectionPool: ConnectionPool?,
    private val retryOnConnectionFailure: Boolean,
    private val retryLimit: Int?,
    connectionTimeout: Long,
    )
```

Agar bu konstruktor ochiq bo'lganida, mijoz kod taxminan shunday ko'rinardi:

```kotlin
NiceHttpClient("https://example.com/", emptyMap(), emptyMap(), 5000, 5000, cache, null, true, 4, 5000)
```

Qaysi `5000` read timeout, qaysi biri connection timeout? `true` nimani bildiradi? Ko'pchilik
parametr ixtiyoriy, lekin ularni baribir yozishga to'g'ri keladi. Parametrlarni adashtirib
yuborish oson, kompilyator esa buni sezmaydi (turi bir xil).

Ikkinchi muammo: obyektni bo'sh yaratib, keyin setter'lar bilan to'ldirsak, obyekt bir muddat
**chala** holatda yuradi va uni kimdir shu holatda ishlatib yuborishi mumkin.

## 2. Yechim g'oyasi

Builder qurish ishini alohida obyektga beradi:

- **Builder** har bir qadamni (`buildName()`, `readTimeout(...)`) alohida metod qilib beradi;
- **Director** (ixtiyoriy) qadamlarni qaysi **tartibda** chaqirishni biladi, ya'ni "retsept"ni
  saqlaydi;
- natija (**Product**) faqat oxirida, hamma qadamlar tugagach olinadi.

Hayotiy o'xshatish: **uy qurilishi**. Prorab (Director) tartibni biladi: avval poydevor, keyin
devor, keyin tom. Brigada (Builder) har bir qadamni o'z materiali bilan bajaradi: g'isht uy
brigadasi bir xil, yog'och uy brigadasi boshqacha. Prorab bir xil, retsept bir xil, natija
esa har xil uy.

Loyihada Builder'ning ikki ko'rinishi bor:

| Ko'rinish                           | Papka          | Xususiyati                                                              |
|:------------------------------------|:---------------|:------------------------------------------------------------------------|
| **Klassik GoF Builder** (Director bilan) | `builder`      | Abstract builder, ikkita konkret builder, qadamlar tartibini `Director` boshqaradi |
| **Fluent builder** (Joshua Bloch uslubi) | `builder_http` | Product ichidagi nested `Builder`, standart qiymatlar, metodlar zanjiri va `build()` |

## 3. Tuzilma

| Rol                  | Vazifasi                                         | `builder` misolida                                  | `builder_http` misolida              |
|:---------------------|:-------------------------------------------------|:----------------------------------------------------|:-------------------------------------|
| **Director**         | Qadamlarni to'g'ri tartibda chaqiradi            | `Director`                                          | Yo'q, tartibni mijozning o'zi tanlaydi |
| **Builder**          | Qurish qadamlarining umumiy shartnomasi          | `WebsiteBuilder` (`abstract`)                       | `NiceHttpClient.Builder`             |
| **Concrete Builder** | Qadamlarni aniq qiymatlar bilan bajaradi         | `SimpleWebsiteBuilder`, `EnterpriseWebsiteBuilder`  | `NiceHttpClient.Builder` (bitta klass ikkala rolni bajaradi) |
| **Product**          | Yig'ilgan natija                                 | `Website`                                           | `NiceHttpClient`                     |
| **Client**           | Builder'ni tanlaydi va natijani oladi            | `Main.kt`                                           | `Main.kt`                            |

## 4. Misol: `builder` (Website + Director)

Vazifa: ikki xil sayt paketini yig'ish. **Simple** paket arzon va Tilda'da, **Enterprise** paket
qimmat va WordPress'da. Yig'ish tartibi ikkalasida bir xil.

### 4.1 Fayllar va rollar

| Fayl                          | Rol                  | Vazifasi                                                                 |
|:------------------------------|:---------------------|:-------------------------------------------------------------------------|
| `Website.kt`                  | **Product**          | Uchta `private` maydon (`name`, `cms`, `price`), setter'lar va `toString()` |
| `Cms.kt`                      | Ma'lumot (`enum`)    | `WORDPRESS`, `TILDA`                                                     |
| `WebsiteBuilder.kt`           | **Builder**          | `abstract` klass: `website` maydoni, `createWebsite()` va uchta abstract qadam |
| `SimpleWebsiteBuilder.kt`     | **Concrete Builder** | Arzon paket qiymatlari                                                   |
| `EnterpriseWebsiteBuilder.kt` | **Concrete Builder** | Qimmat paket qiymatlari                                                  |
| `Director.kt`                 | **Director**         | `setWebsite(builder)` va `buildWebsite()`: qadamlarni tartib bilan chaqiradi |
| `Main.kt`                     | **Client**           | Bitta `Director` bilan ikkala builder'dan sayt yig'adi                   |

Konkret builder'lar har bir qadamda nima qiladi:

| Qadam          | `SimpleWebsiteBuilder`       | `EnterpriseWebsiteBuilder` |
|:---------------|:-----------------------------|:---------------------------|
| `buildName()`  | `"Simple Website Builder"`   | `"Enterprise Website"`     |
| `buildCms()`   | `Cms.TILDA`                  | `Cms.WORDPRESS`            |
| `buildPrice()` | `500`                        | `1000`                     |

### 4.2 Klass diagrammasi

![Builder (Website) — klass diagrammasi](../../../assets/creational/builder-website-class.png)

`Director` builder'ni **tashqaridan oladi** (`o--`, aggregation) va faqat abstract `WebsiteBuilder`
bilan gaplashadi. `Website`ni esa builder o'zi yaratadi (`*--`, composition). Kursiv metodlar
`abstract`.

### 4.3 Kod tahlili

**`WebsiteBuilder.kt`**: qadamlar shartnomasi. Har bir qadam `WebsiteBuilder` qaytaradi, shuning
uchun ularni zanjir qilib chaqirish mumkin.

```kotlin
abstract class WebsiteBuilder {
    var website: Website? = null

    fun createWebsite(): WebsiteBuilder {
        website = Website()
        return this
    }

    abstract fun buildName(): WebsiteBuilder

    abstract fun buildCms(): WebsiteBuilder

    abstract fun buildPrice(): WebsiteBuilder
}
```

`createWebsite()` umumiy qadam (hamma builder'da bir xil), shuning uchun u bazaviy klassda yozilgan.
Qolgan uchta qadam har bir builder'da boshqacha.

**`SimpleWebsiteBuilder.kt`**: konkret builder. Har bir qadam yarim tayyor `website`ni to'ldiradi
va `this` qaytaradi.

```kotlin
class SimpleWebsiteBuilder : WebsiteBuilder() {
    override fun buildName():WebsiteBuilder {
        website!!.setName("Simple Website Builder")
        return this
    }

    override fun buildCms() :WebsiteBuilder{
        website!!.setCms(Cms.TILDA)
        return this
    }

    override fun buildPrice():WebsiteBuilder {
        website!!.setPrice(500)
        return this
    }
}
```

`EnterpriseWebsiteBuilder` aynan shunday tuzilgan, faqat qiymatlari boshqa (`"Enterprise Website"`,
`Cms.WORDPRESS`, `1000`) va `website!!` o'rniga `website?.` ishlatilgan.

**`Director.kt`**: retsept bitta joyda.

```kotlin
class Director() {
    private var builder: WebsiteBuilder? = null

    fun setWebsite(builder: WebsiteBuilder) {
        this.builder = builder
    }

    fun buildWebsite(): Website? {
        if (builder == null) {
            println("Please set the Website builder first.")
            return null
        }
        return builder!!.createWebsite().buildName().buildPrice().buildCms().website
    }
}
```

- `Director` qaysi builder bilan ishlayotganini bilmaydi, unga faqat `WebsiteBuilder` kerak.
- Qadamlar tartibi (`createWebsite` → `buildName` → `buildPrice` → `buildCms`) faqat shu yerda
  yozilgan. Yangi paket qo'shilsa (masalan `ShopWebsiteBuilder`), `Director` o'zgarmaydi.
- Builder o'rnatilmagan bo'lsa, ogohlantirish chiqadi va `null` qaytadi.

**`Main.kt`**: bitta `Director`, ikkita builder.

```kotlin
fun main(args: Array<String>) {
    val director = Director()

    director.setWebsite(SimpleWebsiteBuilder())
    println(director.buildWebsite())

    director.setWebsite(EnterpriseWebsiteBuilder())
    println(director.buildWebsite())
}
```

### 4.4 Qanday ishlaydi

![Builder (Website) — Director qadamlari](../../../assets/creational/builder-website-sequence.png)

1. `Main` `Director`ga `SimpleWebsiteBuilder`ni beradi.
2. `buildWebsite()` chaqiriladi. `Director` builder'dan avval bo'sh `Website` yaratishni so'raydi
   (`createWebsite()`).
3. Keyin ketma-ket `buildName()`, `buildPrice()`, `buildCms()` chaqiriladi. Har bir qadam
   `Website`ning bitta maydonini to'ldiradi va builder'ning o'zini qaytaradi.
4. Oxirida `Director` tayyor `website`ni olib, `Main`ga qaytaradi.
5. `Main` builder'ni `EnterpriseWebsiteBuilder`ga almashtiradi. Aynan shu qadamlar takrorlanadi,
   lekin natija boshqa sayt bo'ladi.

### 4.5 Natija

`creational.builder.MainKt` ishga tushirilganda (haqiqiy natija):

```
Website{name='Simple Website Builder', cms=TILDA, price=500}
Website{name='Enterprise Website', cms=WORDPRESS, price=1000}
```

Retsept bir xil, builder boshqa, natija ham boshqa. Builder pattern'ning asosiy g'oyasi shu.

## 5. Misol: `builder_http` (NiceHttpClient), qisqacha

Bu misolda Director yo'q. Builder **product ichida nested klass** sifatida yozilgan va har bir
sozlamaning standart qiymati bor. Mijoz faqat o'ziga kerakli sozlamalarni o'zgartiradi:

```kotlin
val niceHttpClient = NiceHttpClient.Builder(baseUrl = "https://apisozo.azamov.me/").build()
val response = niceHttpClient.get("api/contents/providers/qq")
```

`Main.kt` hech narsani o'zgartirmaydi, hamma qiymatlar standart (timeout'lar 5000 ms, 4 ta urinish
va hokazo). Kerak bo'lsa, zanjirga qo'shiladi. Masalan (bu qator loyihada yo'q, faqat API'ni
ko'rsatish uchun):

```kotlin
val client = NiceHttpClient.Builder("https://example.com/")
    .addHeader("Accept", "application/json")
    .readTimeout(10_000)
    .setRetryLimit(2)
    .build()
```

- `NiceHttpClient` konstruktori `private`, ya'ni obyektni **faqat** `Builder.build()` orqali olish
  mumkin.
- Ichkarida OkHttp'ning o'z builder'lari ham ishlatiladi: `OkHttpClient.Builder()`,
  `Request.Builder()`, `FormBody.Builder()`, `CacheControl.Builder()`. Builder pattern Java/Kotlin
  kutubxonalarida juda keng tarqalgan.

![Builder (NiceHttpClient) — klass diagrammasi](../../../assets/creational/builder-http-class.png)

`Main` faqat `Builder` bilan gaplashadi, `build()` tayyor `NiceHttpClient`ni qaytaradi, so'rov
natijasi esa `Resource` (`Success` yoki `Error`) ichida keladi.

Retry mantig'i, xatolar ierarxiyasi va kodning to'liq tahlili alohida hujjatda:
**[builder_http/README.md](../builder_http/README.md)**.

## 6. Ikki yondashuv: Director va fluent builder

| Mezon                     | Klassik GoF (`builder`)                              | Fluent builder (`builder_http`)                          |
|:--------------------------|:-----------------------------------------------------|:---------------------------------------------------------|
| Qadamlar tartibi          | `Director` belgilaydi                                | Mijoz o'zi tanlaydi                                      |
| Builder'lar soni          | Bir nechta (`Simple`, `Enterprise`)                  | Bitta (`NiceHttpClient.Builder`)                         |
| Qiymatlar qayerda         | Konkret builder ichida "qotirilgan"                  | Mijoz beradi, bo'lmasa standart qiymat                    |
| Natija qanday olinadi     | `builder.website` (Director orqali)                  | `build()`                                                |
| Product konstruktori      | Ochiq (`Website()`)                                  | `private`, faqat `build()` orqali                         |
| Qachon qulay              | Bir nechta tayyor "paket" (retsept) kerak bo'lganda  | Ko'p ixtiyoriy sozlamali bitta obyekt yig'ilganda         |

## 7. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- obyektda ko'p ixtiyoriy parametr bor (HTTP client, so'rov, hisobot, SQL so'rovi);
- obyekt bir nechta qadamda yig'iladi va qadamlar tartibi muhim;
- bir xil jarayon bilan turli natijalar kerak (Simple / Enterprise sayt);
- tayyor obyekt **o'zgarmas** (immutable) bo'lishi va chala holatda ko'rinmasligi kerak;
- Java bilan ishlash (Java'da named va default argument yo'q).

**Kerak emas:**

- parametrlar 2–4 ta: Kotlin'da **named va default argument** yetarli:
  `Website(name = "Shop", cms = Cms.TILDA)`;
- obyektning nusxasini biroz o'zgartirib olish kerak: `data class`ning `copy()` metodi bor;
- Kotlin'da konfiguratsiya uchun ko'pincha DSL (`apply { }`, `buildString { }`) qulayroq.

## 8. Afzalliklari va kamchiliklari

| Afzalliklari                                                         | Kamchiliklari                                                            |
|:---------------------------------------------------------------------|:-------------------------------------------------------------------------|
| Kod o'qilishi oson: `.readTimeout(10_000)` nima ekani ko'rinib turadi | Klasslar soni ko'payadi (builder, director)                              |
| Ixtiyoriy parametrlar va standart qiymatlar qulay                    | Product'ning har bir maydoni builder'da takrorlanadi                     |
| Bir xil retsept bilan turli natija (Director)                        | Kotlin'da named/default argument ko'p hollarda yetarli, builder ortiqcha bo'lib qolishi mumkin |
| Product chala holatda tashqariga chiqmaydi                           | Majburiy maydon unutilsa, xato faqat runtime'da ma'lum bo'ladi (kompilyator tekshirmaydi) |
| Qurish mantig'i (Single Responsibility) product'dan ajraladi         |                                                                          |

## 9. Kod bo'yicha eslatmalar

Kod to'g'ri ishlaydi. `builder` papkasi bo'yicha keyinchalik o'ylab ko'rish mumkin bo'lgan joylar
(`builder_http` eslatmalari [o'z hujjatida](../builder_http/README.md#10-kod-boyicha-eslatmalar)):

- `SimpleWebsiteBuilder` `website!!` ishlatadi, `EnterpriseWebsiteBuilder` esa `website?.`.
  `createWebsite()` chaqirilmasa, birinchisi `NullPointerException` beradi, ikkinchisi esa
  **jimgina hech narsa qilmaydi**. Bir xil yondashuv tanlash yaxshiroq.
- `WebsiteBuilder.website` ochiq (`public`) `var`. Tashqaridan istalgan payt o'zgartirish yoki
  `null` qilish mumkin. Odatda builder ichki holatni yashiradi va natijani `getResult()`/`build()`
  orqali beradi.
- `Website` o'zgaruvchan (setter'lari ochiq), ya'ni qurib bo'lingandan keyin ham o'zgartirsa bo'ladi.
  Builder'ning bir afzalligi o'zgarmas product edi: masalan `class Website(val name: String, val cms: Cms, val price: Int)`
  va builder qiymatlarni yig'ib, oxirida bitta konstruktor chaqiradi.
- `Director` builder'ni nullable maydonda saqlaydi va `Website?` qaytaradi. Builder'ni to'g'ridan-to'g'ri
  parametr qilib bersa (`buildWebsite(builder: WebsiteBuilder): Website`), `null` tekshiruvi kerak
  bo'lmaydi.
- `Director.kt` birinchi qatorida `package creational.builder;` (oxirida `;`) va `class Director()`
  (bo'sh qavslar). Ikkalasi ham ortiqcha, lekin zararsiz.

## 10. O'xshash patternlar bilan farqi

| Mezon            | Builder                                           | [Abstract Factory](../abstractfactory/README.md)  | [Prototype](../prototype/README.md)         |
|:-----------------|:--------------------------------------------------|:--------------------------------------------------|:--------------------------------------------|
| Nima yaratadi    | **Bitta murakkab** obyekt                         | O'zaro mos obyektlar **oilasi**                   | Mavjud obyektning **nusxasi**               |
| Qanday           | Qadamma-qadam, natija oxirida (`build()`)         | Har bir `create...()` darhol tayyor obyekt beradi | `clone()` darhol tayyor nusxa beradi        |
| Asosiy savol     | "Qanday yig'aman?"                                | "Qaysi oiladan olaman?"                           | "Qaysi namunadan ko'chiraman?"              |
| Loyihadagi misol | `Website`, `NiceHttpClient`                       | `PaymentFactory` (Click / Payme)                  | `Document`, `GameCharacter`                 |

## 11. Ishga tushirish

**IntelliJ IDEA:** faylni oching va `main` yonidagi yashil ▶ tugmasini bosing:

```
src/creational/builder/Main.kt
src/creational/builder_http/Main.kt
```

**Terminal** (loyiha ildizidan):

```bash
./gradlew -q --console=plain runPattern -PmainClass=creational.builder.MainKt
./gradlew -q --console=plain runPattern -PmainClass=creational.builder_http.MainKt
```

> `builder_http` misoli haqiqiy serverga (`https://apisozo.azamov.me/`) so'rov yuboradi, shuning
> uchun internet kerak va natija server javobiga bog'liq.
