# Singleton (Yagona obyekt)

> **Turkum:** Creational · **Misollar:** `ProgrammingLogg`, `DatabaseHelper`, `TestObject` (hammasi shu papkada)

**Singleton** klassdan butun dastur davomida **faqat bitta obyekt** yaratilishini kafolatlaydi va shu
obyektga bitta umumiy kirish nuqtasini beradi (`getInstance()`).

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: `singleton` papkasi](#4-misol-singleton-papkasi)
5. [Qachon ishlatiladi / qachon kerak emas](#5-qachon-ishlatiladi--qachon-kerak-emas)
6. [Afzalliklari va kamchiliklari](#6-afzalliklari-va-kamchiliklari)
7. [Kod bo'yicha eslatmalar](#7-kod-boyicha-eslatmalar)
8. [O'xshash patternlar bilan farqi](#8-oxshash-patternlar-bilan-farqi)
9. [Ishga tushirish](#9-ishga-tushirish)

---

## 1. Muammo

Ba'zi obyektlar dasturda **bitta bo'lishi kerak**:

- **logger**: hamma log'lar bitta joyga, bitta formatda yozilishi kerak;
- **ma'lumotlar bazasi bilan ishlovchi helper**: har safar yangi ulanish ochish qimmat;
- **konfiguratsiya**, **kesh**, **connection pool** va hokazo.

Agar har bir klass o'zi uchun `ProgrammingLogg()` yoki `DatabaseHelper()` yaratsa:

```
OrderService   -> ProgrammingLogg #1
PaymentService -> ProgrammingLogg #2
UserService    -> ProgrammingLogg #3   <- uchta logger, uchta resurs, holat bir-biridan bexabar
```

Resurs isrof bo'ladi, holat (masalan, ochiq fayl yoki ulanish) obyektlar o'rtasida bo'linib ketadi.
Bundan tashqari, bir nechta thread bir vaqtda "birinchi" obyektni yaratmoqchi bo'lsa, ikkita
obyekt paydo bo'lib qolishi mumkin.

## 2. Yechim g'oyasi

Singleton uchta oddiy qoidaga tayanadi:

1. **Konstruktor `private`**: tashqaridan `ProgrammingLogg()` deb yozib bo'lmaydi.
2. **Yagona obyekt klassning o'zida saqlanadi**: Kotlin'da `static` yo'q, uning o'rnini
   `companion object` bajaradi.
3. **Obyektni olishning yagona yo'li `getInstance()`**: birinchi chaqiruvda obyekt yaratiladi
   (lazy), keyingi chaqiruvlarda o'sha obyekt qaytariladi.

Hayotiy o'xshatish: maktabda **bitta direktor** bor. Kim "direktorni chaqiring" desa ham,
yangi direktor tayinlanmaydi, o'sha bitta odam keladi.

## 3. Tuzilma

| Rol                   | Vazifasi                                                   | Loyihadagi klass / a'zo                                   |
|:----------------------|:-----------------------------------------------------------|:----------------------------------------------------------|
| **Singleton**         | O'zining yagona obyektini saqlaydi va uni beradi           | `ProgrammingLogg`, `DatabaseHelper`, `TestObject`         |
| **Private constructor** | Tashqaridan yangi obyekt yaratishni taqiqlaydi           | `class ProgrammingLogg private constructor()`             |
| **Static field**      | Yagona obyekt saqlanadigan joy                             | `companion object` ichidagi `instance` / `databaseHelper` |
| **Access point**      | Obyektni olishning yagona yo'li                            | `getInstance()`                                           |
| **Client**            | Obyektni faqat `getInstance()` orqali oladi                | `main.kt`                                                 |

Loyihada Singleton'ning **uch xil** yozilishi bor:

| Klass             | Usul                                     | Thread-safe? | Har chaqiruvda lock? |
|:------------------|:-----------------------------------------|:------------:|:--------------------:|
| `ProgrammingLogg` | `@Volatile` + double-checked locking     | ✅           | Yo'q (faqat birinchi marta) |
| `DatabaseHelper`  | `lateinit` + har safar `synchronized`    | ✅           | Ha                   |
| `TestObject`      | Kotlin `object` (til darajasida)         | ✅           | Yo'q (JVM kafolatlaydi) |

## 4. Misol: `singleton` papkasi

### 4.1 Fayllar va rollar

| Fayl                 | Rol                         | Vazifasi                                                                 |
|:---------------------|:----------------------------|:-------------------------------------------------------------------------|
| `ProgrammingLogg.kt` | **Singleton**               | Logger. `log(message)` va `showError(message)` (oldiga `ERR:` qo'shadi)  |
| `DatabaseHelper.kt`  | **Singleton**               | Baza helper'i. `getData()` va `executeQuery(query)` (hozircha faqat matn chiqaradi) |
| `TestObject.kt`      | **Singleton** (Kotlin `object`) | Bo'sh `object`. Kotlin'da Singleton'ning eng qisqa yozilishini ko'rsatadi |
| `main.kt`            | **Client**                  | `ProgrammingLogg`ni ikki marta oladi va ikkalasi bitta obyekt ekanini tekshiradi |

### 4.2 Klass diagrammasi

![Singleton — klass diagrammasi](../../../assets/creational/singleton-class.png)

Tagiga chizilgan a'zolar (`instance`, `getInstance()`) `companion object`ga tegishli, ya'ni
obyektga emas, **klassga** bog'langan (Java'dagi `static`). Konstruktorlar oldidagi `-` ular
`private` ekanini bildiradi.

### 4.3 Kod tahlili

**`ProgrammingLogg.kt`**: double-checked locking.

```kotlin
class ProgrammingLogg private constructor() {

    companion object {
        @Volatile
        private var instance: ProgrammingLogg? = null
        fun getInstance(): ProgrammingLogg {
            return instance ?: synchronized(this) {
                instance ?: ProgrammingLogg().also { instance = it }
            }
        }
    }

    fun log(message: String) {
        println(message)
    }

    fun showError(message: String) {
        println("ERR:$message")
    }
}
```

`getInstance()` ichidagi bitta qatorni bo'laklab ko'ramiz:

| Qism                                   | Ma'nosi                                                                     |
|:---------------------------------------|:----------------------------------------------------------------------------|
| `instance ?: ...`                      | **1-tekshiruv.** Obyekt bor bo'lsa, lock olmasdan darhol qaytariladi (tez yo'l) |
| `synchronized(this) { ... }`           | Obyekt yo'q bo'lsa, lock olinadi. Bir vaqtda faqat bitta thread ichkariga kiradi |
| ichkaridagi `instance ?: ...`          | **2-tekshiruv.** Kutib turgan paytda boshqa thread obyektni yaratib qo'ygan bo'lishi mumkin |
| `ProgrammingLogg().also { instance = it }` | Obyekt yaratiladi, `instance`ga yoziladi va o'zi qaytariladi            |

`@Volatile` nima uchun kerak? U ikki narsani kafolatlaydi:

- bitta thread `instance`ga yozgan qiymatni boshqa thread'lar **darhol ko'radi** (protsessor keshida
  eski `null` qolib ketmaydi);
- JVM buyruqlar tartibini almashtirib, boshqa thread'ga **chala qurilgan** obyektni ko'rsatib
  qo'ymaydi.

`@Volatile`siz 1-tekshiruv (lock'siz o'qish) xavfli bo'lib qoladi.

**`DatabaseHelper.kt`**: oddiyroq, lekin har chaqiruvda lock oladigan variant.

```kotlin
class DatabaseHelper private constructor() {
    companion object {
        @Volatile
        private lateinit var databaseHelper: DatabaseHelper
        fun getInstance(): DatabaseHelper {
            synchronized(DatabaseHelper::class) {
                if (!::databaseHelper.isInitialized) {
                    databaseHelper = DatabaseHelper()
                }
                return databaseHelper
            }
        }
    }
    ...
}
```

> Parcha qisqartirilgan: `getData()` va `executeQuery()` metodlari `...` bilan almashtirildi.

- `lateinit var` "keyinroq to'ldiriladi" degani. `::databaseHelper.isInitialized` bilan u
  to'ldirilganmi yoki yo'qmi tekshiriladi.
- Butun tekshiruv `synchronized` ichida, shuning uchun bu variant ham to'g'ri ishlaydi. Narxi:
  obyekt allaqachon bor bo'lsa ham, **har bir** `getInstance()` lock oladi.

**`TestObject.kt`**: Kotlin'ning o'zi beradigan Singleton.

```kotlin
object TestObject {

}
```

`object` kalit so'zi yuqoridagi hamma ishni kompilyatorga topshiradi: konstruktor `private` bo'ladi,
yagona obyekt `INSTANCE` nomli static maydonda saqlanadi va klass birinchi marta ishlatilganda
yaratiladi. JVM klass yuklanishini o'zi sinxronlaydi, shuning uchun bu usul ham thread-safe.
Kompilyatsiyadan keyin taxminan quyidagi Java klassiga aylanadi:

```java
public final class TestObject {
   public static final TestObject INSTANCE;
   private TestObject() { }
   static { INSTANCE = new TestObject(); }
}
```

Kotlin kodida esa unga shunchaki `TestObject` deb murojaat qilinadi, `getInstance()` kerak emas.

**`main.kt`**: mijoz kod.

```kotlin
fun main(args: Array<String>) {
    val logg = ProgrammingLogg.getInstance()
    val logg2 = ProgrammingLogg.getInstance()
    logg.showError("GG is wrong")
    logg2.log("two instances hashcodes: ${System.identityHashCode(logg)} | ${System.identityHashCode(logg2)}")

    val databaseHelper = DatabaseHelper.getInstance()

    databaseHelper.executeQuery("select * from instances limit 1")
}
```

> Parchadan ortiqcha bo'sh qatorlar olib tashlangan, kod o'zgarmagan.

`System.identityHashCode()` obyektning xotiradagi "shaxsiy raqami"ni beradi (`hashCode()` override
qilingan bo'lsa ham). Ikkala raqam teng bo'lsa, `logg` va `logg2` **bitta obyekt**.

### 4.4 Qanday ishlaydi

`ProgrammingLogg.getInstance()` ichidagi qaror daraxti:

![Singleton — getInstance() oqimi](../../../assets/creational/singleton-flow.png)

1. Birinchi tekshiruv lock'siz bajariladi. Obyekt bor bo'lsa (birinchi chaqiruvdan keyin har doim
   shunday), metod shu yerning o'zida tugaydi.
2. Obyekt yo'q bo'lsa, `synchronized(this)` bilan lock olinadi.
3. Lock ichida yana tekshiriladi, chunki boshqa thread shu orada obyektni yaratib qo'ygan
   bo'lishi mumkin.
4. Haqiqatan ham yo'q bo'lsa, obyekt yaratiladi va `instance`ga yoziladi.
5. Lock bo'shatiladi va `instance` qaytariladi.

Nega ikkinchi tekshiruv shart? Ikki thread bir vaqtda kelgan holatni ko'raylik:

![Singleton — ikki thread bir vaqtda getInstance() chaqirganda](../../../assets/creational/singleton-sequence.png)

Bu diagramma **tushuntirish uchun chizilgan ssenariy** (`main.kt` bitta thread'da ishlaydi).
Ikkala thread ham 1-tekshiruvda `null` ko'radi. Thread A lock'ni oladi va obyektni yaratadi,
Thread B esa kutadi. B ichkariga kirganda 2-tekshiruv obyekt allaqachon borligini ko'radi va
ikkinchi nusxa yaratilmaydi. Keyingi barcha chaqiruvlar lock'ga umuman tegmaydi.

### 4.5 Natija

`creational.singleton.MainKt` ishga tushirilganda (haqiqiy natija):

```
ERR:GG is wrong
two instances hashcodes: 1581781576 | 1581781576
Query successfully executed
```

- 1-qator: `showError()` xabar oldiga `ERR:` qo'shdi.
- 2-qator: ikkala o'zgaruvchining `identityHashCode`'i bir xil, demak `getInstance()` ikkinchi
  marta yangi obyekt yaratmadi. Raqamning o'zi har ishga tushirishda boshqacha bo'ladi, lekin
  ikkalasi doim **teng** chiqadi.
- 3-qator: `DatabaseHelper` ham `getInstance()` orqali olindi va `executeQuery()` ishladi.

## 5. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- obyekt **tabiatan bitta** bo'lishi kerak: logger, konfiguratsiya, kesh, connection pool;
- obyektni yaratish qimmat va uni hamma joyda qayta ishlatish mumkin;
- holatsiz (stateless) yordamchi obyektlar, masalan, konkret fabrikalar (`ClickFactory`ni ham
  `object` qilsa bo'lardi).

**Kerak emas:**

- obyekt ichida **o'zgaruvchan holat** bor va u testlarga ta'sir qiladi (bir test qoldirgan holat
  keyingisini buzadi);
- ertaga ikkita nusxa kerak bo'lib qolishi mumkin (masalan, ikki xil baza);
- loyihada DI (Koin, Hilt, Spring) bor: u obyektning "bitta bo'lishi"ni (scope) o'zi boshqaradi va
  testda almashtirib qo'yish oson bo'ladi;
- Singleton faqat "hamma joydan oson olish" uchun kerak bo'lsa: bu niqoblangan global o'zgaruvchi.

## 6. Afzalliklari va kamchiliklari

| Afzalliklari                                                        | Kamchiliklari                                                                   |
|:--------------------------------------------------------------------|:--------------------------------------------------------------------------------|
| Obyekt bitta bo'lishi **kafolatlanadi**                             | **Global holat**: kim, qachon o'zgartirgani ko'rinmaydi                          |
| Lazy: obyekt birinchi kerak bo'lganda yaratiladi                    | Bog'liqlik yashirin: `getInstance()` metod ichida chaqiriladi, konstruktorda ko'rinmaydi |
| Hamma joydan bitta yo'l bilan olinadi                              | Testda soxta (mock) obyekt bilan almashtirish qiyin                              |
| Resurs tejaladi (bitta ulanish, bitta fayl)                         | Klass ikki ishni bajaradi: o'z vazifasi + o'z hayot siklini boshqarish (SRP buziladi) |
| Kotlin'da `object` bilan bir qatorda yoziladi                       | Qo'lda yozilganda multithreading'ga e'tibor kerak (`@Volatile`, 2-tekshiruv)      |

## 7. Kod bo'yicha eslatmalar

Kod to'g'ri ishlaydi. Quyidagilar keyinchalik e'tibor berish mumkin bo'lgan joylar:

- `main.kt` va `DatabaseHelper.kt` da `import javax.xml.crypto.Data` ishlatilmaydi, uni olib
  tashlash mumkin.
- `DatabaseHelper.executeQuery(query)` `query` parametrini ishlatmaydi, `getData()` esa `main`da
  chaqirilmaydi. Hozircha bu "baza" faqat matn chiqaradi.
- `DatabaseHelper`da hamma o'qish va yozish `synchronized` ichida bo'lgani uchun `@Volatile`
  ortiqcha (zarari yo'q). Lekin har chaqiruvda lock olinadi, `ProgrammingLogg` usuli tezroq.
- `TestObject` bo'sh va hech qayerda ishlatilmaydi. Unga bitta metod qo'shib, `main`da
  `TestObject.someMethod()` deb chaqirsa, misol to'liqroq bo'lardi.
- Fayl nomi `main.kt` kichik harf bilan (boshqa papkalarda `Main.kt`). Kotlin baribir
  `creational.singleton.MainKt` klassini yaratadi, shuning uchun ishga tushirishga ta'sir qilmaydi.
- Kotlin'da qo'lda double-checked locking yozish o'rniga ko'pincha `by lazy` ishlatiladi. Uning
  standart rejimi (`SYNCHRONIZED`) xuddi shu mantiqni ichida bajaradi. Masalan (loyihada yo'q,
  faqat taqqoslash uchun):

  ```kotlin
  class ProgrammingLogg private constructor() {
      companion object {
          val instance: ProgrammingLogg by lazy { ProgrammingLogg() }
      }
  }
  ```

## 8. O'xshash patternlar bilan farqi

| Taqqoslash                         | Farqi                                                                                                     |
|:-----------------------------------|:----------------------------------------------------------------------------------------------------------|
| Singleton va Kotlin `object`       | G'oya bir xil. `object` tilning o'zida: kamroq kod, xato qilish imkoni yo'q. Qo'lda yozilgan variant konstruktor parametri yoki maxsus lazy mantiq kerak bo'lganda foydali |
| Singleton va top-level funksiyalar | Funksiyalar holat saqlamaydi va interfeysni implement qila olmaydi. Singleton esa obyekt: uni parametr sifatida berish, interfeys orqali almashtirish mumkin |
| Singleton va **Flyweight**         | Singleton: butun klass uchun **bitta** obyekt. Flyweight: har bir **noyob ichki holat** uchun bittadan umumiy obyekt (masalan, har bir blok turi uchun bitta), ularni fabrika boshqaradi ([`src/structural/flyweight`](../../structural/flyweight)) |
| Singleton va **Abstract Factory**  | Bir-birini to'ldiradi: holatsiz konkret fabrika (`ClickFactory`) odatda bitta bo'lishi yetarli, uni Singleton (`object`) qilish mumkin ([`abstractfactory`](../abstractfactory)) |
| Singleton va **Facade**            | Facade ko'pincha dasturda bitta bo'ladi, lekin uning maqsadi murakkab tizimni soddalashtirish. Singleton esa faqat "nusxalar soni"ni nazorat qiladi |

## 9. Ishga tushirish

**IntelliJ IDEA:** quyidagi faylni oching va `main` yonidagi yashil ▶ tugmasini bosing:

```
src/creational/singleton/main.kt
```

**Terminal** (loyiha ildizidan):

```bash
./gradlew -q --console=plain runPattern -PmainClass=creational.singleton.MainKt
```
