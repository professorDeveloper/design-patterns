# Creational patternlar (yaratuvchi patternlar)

**Creational** patternlar obyektlar **qanday yaratilishi** haqida. Ular `new`/konstruktor chaqiruvini
mijoz koddan yashiradi yoki tartibga soladi. Natijada kod "aynan qaysi klass yaratilayapti" degan
tafsilotga bog'lanib qolmaydi va yaratish jarayoni bir joyda nazorat qilinadi.

[← Bosh sahifa](../../README.md)

## Patternlar

| Pattern                                         | Misol(lar)                                                        | Bir jumlada                                                       |
|:------------------------------------------------|:------------------------------------------------------------------|:------------------------------------------------------------------|
| [**Singleton**](singleton/README.md)            | `ProgrammingLogg`, `DatabaseHelper`, `TestObject`                 | Klassdan faqat bitta nusxa bo'ladi va unga global kirish nuqtasi bor |
| [**Builder**](builder/README.md)                | `Website` + `Director`, [`NiceHttpClient.Builder`](builder_http/README.md) | Murakkab obyekt bosqichma-bosqich yig'iladi                |
| [**Prototype**](prototype/README.md)            | `document` (deep copy), `game` (shallow copy)                     | Yangi obyekt mavjudidan nusxa (`clone()`) olib yaratiladi          |
| [**Abstract Factory**](abstractfactory/README.md) | `ClickFactory`, `PaymeFactory`                                  | Bir-biriga mos obyektlar oilasi aniq klasslarni bilmasdan yaratiladi |

## Qaysi patternni tanlash kerak?

![Creational: qaysi patternni tanlash](../../assets/creational/creational-choose-flow.png)

## Solishtirish

| Savol                                    | Singleton          | Builder                     | Prototype                    | Abstract Factory                 |
|:-----------------------------------------|:-------------------|:----------------------------|:-----------------------------|:---------------------------------|
| Nechta obyekt yaratadi?                  | Faqat **bitta**    | Bitta murakkab obyekt       | Mavjudining **nusxasi**      | Bir-biriga mos **oila**          |
| Asosiy muammo                            | Global yagona resurs | Ko'p parametrli konstruktor | Noldan yaratish qimmat/murakkab | Oilalarni aralashtirib yubormaslik |
| Kotlin'dagi idiomatik muqobil            | `object`           | named/default argumentlar, DSL (`apply {}`) | `data class` + `copy()` | Interfeys + konstruktor orqali DI |
| Loyihadagi misol                         | Logger, DB helper  | Veb-sayt, HTTP client       | Hujjat, o'yin qahramoni      | Click / Payme to'lov tizimi      |

## Kotlin'ga xos eslatmalar

- **Singleton**: Kotlin'da `object` kalit so'zi thread-safe singleton'ni bir qatorda beradi. Qo'lda yozilgan
  *double-checked locking* (`ProgrammingLogg`) Java'dagi klassik usulni tushunish uchun foydali.
- **Builder**: Kotlin'da named va default argumentlar ko'p holatda Builder'ni keraksiz qiladi. Lekin
  validatsiya, bosqichma-bosqich yig'ish yoki Java bilan ishlash kerak bo'lsa (OkHttp, Retrofit), Builder hamon standart.
- **Prototype**: `data class`ning `copy()` metodi **shallow copy** qiladi. Ichida `MutableList` bo'lsa, uni
  alohida nusxalash kerak. Bu `game` misolida ko'rsatilgan.
- **Factory Method** bu papkada alohida misol sifatida yo'q. U [SmartCity](../../smart-city-system/README.md)
  modulidagi `DeviceFactory`da ishlatilgan.

## Ishga tushirish

```bash
./gradlew runPattern -PmainClass=creational.singleton.MainKt
./gradlew runPattern -PmainClass=creational.builder.MainKt
./gradlew runPattern -PmainClass=creational.prototype.document.MainKt
./gradlew runPattern -PmainClass=creational.prototype.game.GameRunnerKt
./gradlew runPattern -PmainClass=creational.abstractfactory.MainKt
```
