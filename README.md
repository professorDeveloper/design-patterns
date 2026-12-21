# Design Patterns in Kotlin

GoF (Gang of Four) dizayn patternlarining zamonaviy **Kotlin**dagi amaliy misollari. Har bir pattern
**o'zbek tilida** batafsil tushuntirilgan, diagrammalar bilan ko'rsatilgan va ishga tushiriladigan kod
bilan mustahkamlangan.

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-25-E76F00?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Kotlin%20DSL-02303A?logo=gradle&logoColor=white)
![Patterns](https://img.shields.io/badge/patterns-20-16A34A)

![Design patterns xaritasi](assets/overview-mindmap.png)

## Mundarija

- [Loyiha haqida](#loyiha-haqida)
- [Creational patternlar](#creational-patternlar)
- [Structural patternlar](#structural-patternlar)
- [Behavioral patternlar](#behavioral-patternlar)
- [Qaysi patternni tanlash kerak?](#qaysi-patternni-tanlash-kerak)
- [Loyiha tuzilmasi](#loyiha-tuzilmasi)
- [Ishga tushirish](#ishga-tushirish)
- [Diagrammalar](#diagrammalar)
- [SmartCity laboratoriya ishi](#smartcity-laboratoriya-ishi)

---

## Loyiha haqida

Har bir pattern papkasida:

- **README.md**: muammo, yechim g'oyasi, hayotiy o'xshatish, fayllar va rollar jadvali, klass va ketma-ketlik
  diagrammalari, kod tahlili, dasturning **haqiqiy** natijasi, afzallik/kamchiliklar va o'xshash patternlar bilan solishtirish;
- bir yoki bir nechta **misol** (har biri alohida papkada, o'z `main` funksiyasi bilan);
- topshiriq matni bo'lsa, o'sha misol papkasida alohida `README.md` / `TASK.md`.

Patternlar uch turkumga bo'lingan:

| Turkum                                       | Savol                                   | Patternlar soni |
|:---------------------------------------------|:----------------------------------------|:---------------:|
| [**Creational**](src/creational/README.md)   | Obyektlar **qanday yaratiladi?**        | 4               |
| [**Structural**](src/structural/README.md)   | Obyektlar **qanday birlashtiriladi?**   | 6               |
| [**Behavioral**](src/behavioral/README.md)   | Obyektlar **qanday muloqot qiladi?**    | 10              |

---

## Creational patternlar

| Pattern                                                  | Misol(lar)                                    | Qisqacha                                                                 |
|:---------------------------------------------------------|:----------------------------------------------|:-------------------------------------------------------------------------|
| [**Singleton**](src/creational/singleton/README.md)      | `ProgrammingLogg`, `DatabaseHelper`, `object` | Butun dastur uchun yagona nusxa va unga global kirish nuqtasi            |
| [**Builder**](src/creational/builder/README.md)          | Website + Director, [HTTP client](src/creational/builder_http/README.md) | Murakkab obyektni bosqichma-bosqich yig'ish        |
| [**Prototype**](src/creational/prototype/README.md)      | Hujjat (deep copy), o'yin qahramoni (shallow copy) | Yangi obyektni mavjudidan nusxa olib yaratish                       |
| [**Abstract Factory**](src/creational/abstractfactory/README.md) | Click / Payme to'lov oilalari         | Bir-biriga mos obyektlar oilasini aniq klasslarini bilmasdan yaratish    |

## Structural patternlar

| Pattern                                                  | Misol(lar)                                    | Qisqacha                                                                 |
|:---------------------------------------------------------|:----------------------------------------------|:-------------------------------------------------------------------------|
| [**Adapter**](src/structural/adapter/README.md)          | Stripe to'lov, Email/Telegram xabar, Database | Mos kelmaydigan interfeysni kerakli interfeysga moslash                 |
| [**Bridge**](src/structural/bridge/README.md)            | O'yin × dasturchi, pult × qurilma             | Abstraksiya va implementatsiyani alohida, mustaqil rivojlantirish       |
| [**Composite**](src/structural/composite/README.md)      | Fayl tizimi, jamoa                            | Daraxt tuzilmasi: alohida obyekt va guruhga bir xil munosabat           |
| [**Decorator**](src/structural/decorator/README.md)      | Buyurtma + sovg'a qadoqlash + tezkor yetkazish | Obyektni o'rab, unga runtime'da yangi imkoniyat qo'shish               |
| [**Facade**](src/structural/facade/README.md)            | Sayohat: mehmonxona + reys + to'lov           | Murakkab quyi tizimlar uchun bitta oddiy interfeys                      |
| [**Flyweight**](src/structural/flyweight/README.md)      | Minecraft bloklari                            | Ko'p obyektlarning umumiy qismini bo'lishib, xotirani tejash            |

## Behavioral patternlar

| Pattern                                                  | Misol(lar)                                    | Qisqacha                                                                 |
|:---------------------------------------------------------|:----------------------------------------------|:-------------------------------------------------------------------------|
| [**Chain of Responsibility**](src/behavioral/cor/README.md) | Auth/Logging zanjiri, qo'llab-quvvatlash xizmati | So'rovni handlerlar zanjiri bo'ylab uzatish                         |
| [**Command**](src/behavioral/command/README.md)          | Aqlli uy pulti, savat tugmalari               | Amalni alohida obyektga aylantirish                                     |
| [**Interpreter**](src/behavioral/interpret/README.md)    | Vakansiyalar filtri (AND / OR qoidalar)       | Kichik qoidalar tilini obyektlar daraxti orqali hisoblash               |
| [**Iterator**](src/behavioral/iterator/README.md)        | Musiqa pleylisti                              | To'plam ichini ochmasdan elementlarni ketma-ket olish                   |
| [**Mediator**](src/behavioral/mediator/README.md)        | Universitet chati, UI dialog                  | Obyektlar muloqotini markaziy vositachi orqali o'tkazish                |
| [**Memento**](src/behavioral/memento/README.md)          | Matn muharriri: Undo / Redo                   | Holatni inkapsulyatsiyani buzmasdan saqlash va qayta tiklash            |
| [**Observer**](src/behavioral/observer/README.md)        | Vakansiya sayti, mahsulot obunasi             | O'zgarish haqida barcha obunachilarga avtomatik xabar berish            |
| [**State**](src/behavioral/state/README.md)              | Inson faoliyati, buyurtma holatlari           | Obyekt xulq-atvorini uning holatiga qarab almashtirish                  |
| [**Strategy**](src/behavioral/strategy/README.md)        | Taksi tariflari                               | Algoritmlarni alohida klasslarga ajratib, runtime'da almashtirish       |
| [**Visitor**](src/behavioral/visitor/README.md)          | Savat: QQS, yetkazib berish, chek             | Klasslarni o'zgartirmasdan ularga yangi amallar qo'shish                |

---

## Qaysi patternni tanlash kerak?

Har bir turkum README'sida "qaysi holatda qaysi pattern" sxemasi bor:

| Creational | Structural | Behavioral |
|:----------:|:----------:|:----------:|
| [![Creational](assets/creational/creational-choose-flow.png)](src/creational/README.md) | [![Structural](assets/structural/structural-choose-flow.png)](src/structural/README.md) | [![Behavioral](assets/behavioral/behavioral-choose-flow.png)](src/behavioral/README.md) |

Tez-tez chalkashtiriladigan juftliklar:

| Juftlik                    | Asosiy farq                                                                                      |
|:---------------------------|:-------------------------------------------------------------------------------------------------|
| **Strategy vs State**      | Strategy'ni **Client tanlaydi**; State'da holatlar **o'zlari** keyingi holatga o'tkazadi          |
| **Decorator vs Adapter**   | Decorator interfeysni **saqlab**, imkoniyat qo'shadi; Adapter interfeysni **boshqasiga moslaydi** |
| **Facade vs Mediator**     | Facade tashqi mijoz uchun **soddalashtiradi**; Mediator ichki obyektlarning **o'zaro** muloqotini boshqaradi |
| **Command vs CoR**         | Command: 1 ga 1, amal har doim bajariladi (undo, navbat); CoR: 1 dan N gacha, istalgan bosqichda to'xtashi mumkin |
| **Prototype vs Flyweight** | Prototype obyektlarni **ko'paytiradi** (nusxa); Flyweight **kamaytiradi** (bitta obyektni bo'lishadi) |
| **Memento vs Command undo** | Memento **butun holat suratini** qaytaradi; Command **teskari amal**ni bajaradi                 |

---

## Loyiha tuzilmasi

```
design-patterns/
├── README.md                  # shu fayl
├── build.gradle.kts           # manbalar src/ ichida; runPattern vazifasi
├── assets/                    # barcha diagrammalar (.mmd manba + .png)
│   ├── creational/  structural/  behavioral/
│   ├── config/mermaid.json    # diagramma uslubi
│   └── render-diagrams.sh     # .mmd -> .png
├── src/
│   ├── creational/            # singleton, builder, builder_http, prototype, abstractfactory
│   ├── structural/            # adapter, bridge, composite, decorator, facade, flyweight
│   ├── behavioral/            # cor, command, interpret, iterator, mediator, memento,
│   │                          # observer, state, strategy, visitor
│   └── dsatify/               # pattern emas: alohida yordamchi eksport skriptlari
└── smart-city-system/         # laboratoriya ishi (alohida Gradle moduli)
```

Paket nomi papka yo'li bilan bir xil, masalan `src/behavioral/strategy/taxi` → `package behavioral.strategy.taxi`.

---

## Ishga tushirish

**Talablar:** JDK 25 (Gradle toolchain o'zi topadi yoki yuklab oladi), internet (birinchi build uchun).

### IntelliJ IDEA

Loyihani oching, kerakli `Main.kt` faylida `main` yonidagi yashil ▶ tugmasini bosing.

### Terminal

Har qanday demoni `runPattern` vazifasi bilan ishga tushirish mumkin:

```bash
./gradlew runPattern -PmainClass=behavioral.strategy.taxi.MainKt
```

<details>
<summary><b>Barcha demolar ro'yxati (<code>mainClass</code> qiymatlari)</b></summary>

| Pattern                 | `mainClass`                                                  |
|:------------------------|:-------------------------------------------------------------|
| Singleton               | `creational.singleton.MainKt`                                |
| Builder                 | `creational.builder.MainKt`                                  |
| Builder (HTTP)          | `creational.builder_http.MainKt` (internet kerak)            |
| Prototype               | `creational.prototype.document.MainKt`, `creational.prototype.game.GameRunnerKt` |
| Abstract Factory        | `creational.abstractfactory.MainKt`                          |
| Adapter                 | `structural.adapter.with_payment.MainKt`, `structural.adapter.with_email.MainKt`, `structural.adapter.with_database.MainKt` |
| Bridge                  | `structural.bridge.game.MainKt`, `structural.bridge.develop.MainKt`, `structural.bridge.device_example.MainRunnerKt` |
| Composite               | `structural.composite.file_system.MainKt`, `structural.composite.with_project.ProjectKt` |
| Decorator               | `structural.decorator.MainKt`                                |
| Facade                  | `structural.facade.travel_example.MainKt`                    |
| Flyweight               | `structural.flyweight.minecraft.MainKt`                      |
| Chain of Responsibility | `behavioral.cor.auth.MainKt`, `behavioral.cor.support_system.MainKt` |
| Command                 | `behavioral.command.smart_home.MainKt`, `behavioral.command.cart_example.MainKt` |
| Interpreter             | `behavioral.interpret.vacancy.MainKt`                        |
| Iterator                | `behavioral.iterator.IteratorKt`, `behavioral.iterator.music_player.PlaylistRunnerKt` |
| Mediator                | `behavioral.mediator.chat.MainKt`, `behavioral.mediator.chat_task.ChatRoomKt`, `behavioral.mediator.ui_components.MainKt` |
| Memento                 | `behavioral.memento.editor.MainKt`                           |
| Observer                | `behavioral.observer.JobSearchKt`, `behavioral.observer.task.MainKt` |
| State                   | `behavioral.state.MainKt`, `behavioral.state.task.MainKt`    |
| Strategy                | `behavioral.strategy.taxi.MainKt`                            |
| Visitor                 | `behavioral.visitor.shop.MainKt`                             |

</details>

> `behavioral.mediator.chat.MainKt` ma'lumotlarni ishchi papkadagi `chats.json` va `users.json` fayllariga
> yozadi. Ular `.gitignore`ga qo'shilgan.

---

## Diagrammalar

Barcha diagrammalar [`assets/`](assets/README.md) papkasida. Har bir `.png` yonida uning
[Mermaid](https://mermaid.js.org/) manbasi (`.mmd`) turadi, shuning uchun diagrammani matn sifatida
tahrirlab, qayta yaratish mumkin:

```bash
./assets/render-diagrams.sh                                   # hammasini
./assets/render-diagrams.sh assets/behavioral/strategy-class.mmd  # bittasini
```

Klass diagrammalaridagi ranglar hamma joyda bir xil ma'noga ega:

| Rang         | Rol                                                                       |
|:-------------|:--------------------------------------------------------------------------|
| 🟨 sariq     | Client (`Main`)                                                           |
| 🟩 yashil    | Markaziy rol: Context, Mediator, Facade, Invoker, Director, Caretaker...  |
| 🟦 ko'k      | Abstraksiya: `interface`, `abstract class`                                |
| ⬜ oq        | Aniq (concrete) implementatsiya                                           |
| ▫️ kulrang   | Ma'lumot modeli: `data class`, `enum`                                     |

---

## SmartCity laboratoriya ishi

[`smart-city-system/`](smart-city-system/README.md): bir nechta patternni (Facade, Factory Method, Builder,
Adapter, Proxy, Singleton) bitta konsol ilovasida birlashtirgan alohida Gradle moduli.

```bash
./gradlew :smart-city-system:run --console=plain
./gradlew :smart-city-system:test
```
