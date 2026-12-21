# Memento (Snapshot, holat nusxasi)

> **Turkum:** Behavioral · **Misol:** [`editor`](editor): matn muharririda Undo / Redo

**Memento** obyektning ichki holatini (state) uning **inkapsulyatsiyasini buzmasdan** saqlab qo'yish va
keyinchalik aynan shu holatga qaytarish imkonini beradi. Holatni obyektning o'zi "suratga oladi" va o'zi
tiklaydi. Tashqi kod esa faqat shu suratlarni saqlab turadi, ichini ko'rmaydi.

## Mundarija

1. [Muammo](#1-muammo)
2. [Yechim g'oyasi](#2-yechim-goyasi)
3. [Tuzilma](#3-tuzilma)
4. [Misol: editor](#4-misol-editor)
5. [Inkapsulyatsiya qanday saqlanadi?](#5-inkapsulyatsiya-qanday-saqlanadi)
6. [Qachon ishlatiladi / qachon kerak emas](#6-qachon-ishlatiladi--qachon-kerak-emas)
7. [Afzalliklari va kamchiliklari](#7-afzalliklari-va-kamchiliklari)
8. [O'xshash patternlar bilan farqi](#8-oxshash-patternlar-bilan-farqi)
9. [Ishga tushirish](#9-ishga-tushirish)

---

## 1. Muammo

Matn muharririga **Ctrl+Z (undo)** va **Ctrl+Y (redo)** qo'shmoqchimiz. Buning uchun har bir
o'zgarishdan oldingi holatni (matn va kursor joyi) qayerdadir saqlash kerak.

**Sodda yo'l:** tarixni boshqaruvchi klass muharrirning maydonlarini o'zi o'qib, o'zi yozadi:

```kotlin
class History(private val editor: TextEditor) {
    fun backup() { saved.add(editor.text to editor.cursor) }
    fun undo() { val (t, c) = saved.removeLast(); editor.text = t; editor.cursor = c }
}
```

Bu yo'lning muammolari:

- `text` va `cursor` **public** bo'lishi kerak. Endi istalgan kod muharrir holatini buzishi mumkin
  (masalan, kursorni matn tashqarisiga qo'yib qo'yadi).
- `History` muharrirning **ichki tuzilishini biladi**. Muharrirga yangi maydon (belgilangan matn, shrift,
  rang) qo'shilsa, `History` ham o'zgaradi.
- Holatni qanday saqlash va tiklash bilimi ikki klass orasida bo'linib ketadi.

## 2. Yechim g'oyasi

- Holatni **egasining o'zi** (`TextEditor`, **Originator**) suratga oladi: `save()` va o'zi tiklaydi: `restore()`.
- Surat (**Memento**) tashqariga **"yopiq quti"** sifatida beriladi: `EditorMemento` interfeysida bitta ham metod yo'q.
- Tarixni boshqaruvchi (`History`, **Caretaker**) qutilarni stekda saqlaydi va kerak bo'lganda qaytarib beradi,
  lekin ichini **ocha olmaydi**.

> **Hayotiy o'xshatish: o'yindagi "Save game".** O'yin o'z holatini (daraja, jon, inventar, joylashuv)
> o'zi saqlaydi. Siz menyuda faqat "Slot 1, Slot 2" ni ko'rasiz va birini tanlab "Load" bosasiz. Slot
> ichidagi ma'lumotni o'qimaysiz va qo'lda o'zgartirmaysiz. Holatni qayta tiklashni o'yinning o'zi bajaradi.

## 3. Tuzilma

| Rol            | Vazifasi                                                                 | Loyihadagi klass                                     |
|:---------------|:-------------------------------------------------------------------------|:-----------------------------------------------------|
| **Originator** | Holati saqlanadigan obyekt. Memento yaratadi (`save`) va undan tiklanadi (`restore`) | `TextEditor`                              |
| **Memento**    | Holatning o'zgarmas surati. Tashqariga "yopiq" ko'rinishda beriladi      | `EditorMemento` (yopiq interfeys) + `TextEditor.Snapshot` (`private`) |
| **Caretaker**  | Memento'larni saqlaydi, qachon saqlash/tiklashni hal qiladi, lekin ichini bilmaydi | `History`                                |
| **Client**     | Muharrir va tarix bilan ishlaydi                                         | `Main.kt`                                            |

---

## 4. Misol: editor

### 4.1. Topshiriq

> Undo/Redo imkoniyatiga ega oddiy matn muharriri yarating.
>
> - `TextEditor`: matn va kursor joyini saqlaydi. `type()`, `moveCursor()`, `moveCursorToEnd()`,
>   `backspace()`, `render()` metodlari bo'lsin. `render()` kursorni `|` belgisi bilan ko'rsatsin.
> - `TextEditor.save()` holat suratini qaytarsin, `restore()` shu suratdan holatni tiklasin.
> - `History`: ikki stek (undo va redo) bilan ishlasin. `edit { ... }` har bir o'zgarishdan oldin holatni
>   avtomatik saqlasin, `undo()` va `redo()` metodlari bo'lsin.
> - Yangi o'zgarish qilinganda redo tarixi tozalansin.
> - `History` muharrirning matni va kursoriga to'g'ridan-to'g'ri murojaat qila olmasin.

### 4.2. Fayllar va rollar

| Fayl                                            | Rol                     | Vazifasi                                                                  |
|:------------------------------------------------|:------------------------|:--------------------------------------------------------------------------|
| [`EditorMemento.kt`](editor/EditorMemento.kt)   | **Memento** (tashqi ko'rinish) | Bo'sh interfeys. Tashqi kod surat ichini ko'rmaydi                 |
| [`TextEditor.kt`](editor/TextEditor.kt)         | **Originator**          | Matn tahrirlash, `save()` / `restore()`. Ichida `private class Snapshot` |
| [`History.kt`](editor/History.kt)               | **Caretaker**           | `undoStack` / `redoStack`, `edit {}`, `undo()`, `redo()`                  |
| [`Main.kt`](editor/Main.kt)                     | **Client**              | Tahrirlash ssenariysini bajaradi va har qadamda holatni chiqaradi         |

### 4.3. Klass diagrammasi

![Memento: klass diagrammasi](../../../assets/behavioral/memento-editor-class.png)

E'tibor bering: `History` faqat `EditorMemento` bilan bog'langan. `Snapshot`ni faqat `TextEditor` yaratadi
va o'qiydi, chunki u `TextEditor` ichida `private` qilib e'lon qilingan.

### 4.4. Kod tahlili

**`EditorMemento.kt`**: "yopiq quti". Unda metod ham, xossa ham yo'q:

```kotlin
interface EditorMemento
```

**`TextEditor.kt`**: Originator. Maydonlar `private`, surat esa `private class`:

```kotlin
class TextEditor {
    private var text: String = ""
    private var cursor: Int = 0

    fun type(input: String) {
        text = text.substring(0, cursor) + input + text.substring(cursor)
        cursor += input.length
    }
    ...
    fun save(): EditorMemento = Snapshot(text, cursor)

    fun restore(memento: EditorMemento) {
        require(memento is Snapshot) { "Unknown memento: $memento" }
        text = memento.text
        cursor = memento.cursor
    }

    private class Snapshot(val text: String, val cursor: Int) : EditorMemento
}
```

- `save()` qaytaradigan tur `EditorMemento`, tashqarida `Snapshot` nomi ko'rinmaydi.
- `restore()` ichida `require(memento is Snapshot)` tekshiruvidan keyin Kotlin **smart cast** qiladi va
  `memento.text` ga murojaat qilish mumkin bo'ladi. Begona memento berilsa, tushunarli xato chiqadi.
- `Snapshot` maydonlari `val`, `String` esa o'zgarmas tur. Shuning uchun suratni keyin hech kim o'zgartira olmaydi.

**`History.kt`**: Caretaker. Ikki stek va bitta muhim qoida bor: *har bir o'zgarishdan oldin saqlash*:

```kotlin
class History(private val editor: TextEditor) {
    private val undoStack = ArrayDeque<EditorMemento>()
    private val redoStack = ArrayDeque<EditorMemento>()

    fun edit(change: TextEditor.() -> Unit) {
        undoStack.addLast(editor.save())
        redoStack.clear()
        editor.change()
    }

    fun undo(): Boolean {
        val memento = undoStack.removeLastOrNull() ?: return false
        redoStack.addLast(editor.save())
        editor.restore(memento)
        return true
    }
    ...
}
```

- `edit` parametri **receiver'li lambda** (`TextEditor.() -> Unit`). Shuning uchun `Main`da
  `history.edit { type("Salom") }` deb yoziladi. Saqlashni unutib qo'yishning iloji yo'q.
- `undo()` hozirgi holatni `redoStack`ga qo'yadi va oldingisini tiklaydi. `redo()` esa teskarisini qiladi.
- Yangi `edit` `redoStack`ni tozalaydi, chunki eski "kelajak" endi yaroqsiz.

**`Main.kt`**: ssenariy:

```kotlin
history.edit { type("Salom") }
history.edit { type(", dunyo!") }
history.edit {
    moveCursor(5)
    type(" Kotlin")
}
history.edit {
    moveCursorToEnd()
    backspace(8)
}
history.undo()
history.undo()
history.redo()
history.edit { type("!") }
val redone = history.redo()
```

### 4.5. Qanday ishlaydi

![Memento: ketma-ketlik diagrammasi](../../../assets/behavioral/memento-editor-sequence.png)

1. `edit { type(", dunyo!") }`: `History` avval `editor.save()` ni chaqiradi. `TextEditor` `Snapshot("Salom", 5)`
   yaratadi va uni `EditorMemento` sifatida qaytaradi. Surat `undoStack`ga tushadi, keyin matn o'zgaradi.
2. `undo()`: `History` oxirgi suratni stekdan oladi. Hozirgi holatni `redoStack`ga saqlaydi va
   `editor.restore(memento)` ni chaqiradi. Muharrir suratdagi `text` va `cursor` ni o'zi o'qib, o'ziga qaytaradi.

Holatlar va steklar butun ssenariy bo'yicha:

![Memento: holatlar oqimi](../../../assets/behavioral/memento-editor-flow.png)

| Qadam                    | Ekrandagi holat             | undo stek | redo stek | Izoh                                     |
|:-------------------------|:----------------------------|:---------:|:---------:|:-----------------------------------------|
| start                    | `"\|"`                       | 0 | 0 | bo'sh                                       |
| type "Salom"             | `"Salom\|"`                  | 1 | 0 | oldingi holat (`""`) saqlandi               |
| type ", dunyo!"          | `"Salom, dunyo!\|"`          | 2 | 0 |                                             |
| insert " Kotlin" at 5    | `"Salom Kotlin\|, dunyo!"`   | 3 | 0 | kursor 5-joyga ko'chib, matn qo'shildi      |
| backspace ×8             | `"Salom Kotlin\|"`           | 4 | 0 | `", dunyo!"` o'chirildi                     |
| undo                     | `"Salom Kotlin\|, dunyo!"`   | 3 | 1 | kursor ham to'g'ri joyga qaytdi             |
| undo                     | `"Salom, dunyo!\|"`          | 2 | 2 |                                             |
| redo                     | `"Salom Kotlin\|, dunyo!"`   | 3 | 1 |                                             |
| type "!"                 | `"Salom Kotlin!\|, dunyo!"`  | 4 | 0 | yangi o'zgarish redo stekni tozaladi        |
| redo → false             | `"Salom Kotlin!\|, dunyo!"`  | 4 | 0 | qaytariladigan narsa yo'q                   |

### 4.6. Natija

`behavioral.memento.editor.MainKt` ishga tushirilganda (haqiqiy natija):

```
start                          "|"                          undo=0 redo=0
type "Salom"                   "Salom|"                     undo=1 redo=0
type ", dunyo!"                "Salom, dunyo!|"             undo=2 redo=0
insert " Kotlin" at 5          "Salom Kotlin|, dunyo!"      undo=3 redo=0
backspace x8                   "Salom Kotlin|"              undo=4 redo=0
undo                           "Salom Kotlin|, dunyo!"      undo=3 redo=1
undo                           "Salom, dunyo!|"             undo=2 redo=2
redo                           "Salom Kotlin|, dunyo!"      undo=3 redo=1
type "!"                       "Salom Kotlin!|, dunyo!"     undo=4 redo=0
redo -> false                  "Salom Kotlin!|, dunyo!"     undo=4 redo=0
```

### 4.7. Talablar bo'yicha tekshiruv

| Talab                                                         | Holati | Qayerda                                  |
|:--------------------------------------------------------------|:------:|:-----------------------------------------|
| `TextEditor`: type, moveCursor, moveCursorToEnd, backspace, render | ✅ | `TextEditor.kt`                         |
| `save()` / `restore()`                                        | ✅     | `TextEditor.kt`                          |
| Ikki stekli `History`, `edit {}`, `undo()`, `redo()`          | ✅     | `History.kt`                             |
| Yangi o'zgarishda redo tozalanadi                             | ✅     | `History.edit`: `redoStack.clear()`      |
| `History` matn va kursorga kira olmaydi                       | ✅     | `private` maydonlar + `private class Snapshot` |

---

## 5. Inkapsulyatsiya qanday saqlanadi?

GoF kitobida Memento'ning ikki "yuzi" bor: Originator uchun **keng** interfeys (hamma ma'lumot ochiq) va
Caretaker uchun **tor** interfeys (hech narsa ochiq emas). Kotlin'da bu shunday amalga oshirilgan:

| Kim ko'radi            | Nimani ko'radi                         | Qanday                                         |
|:-----------------------|:---------------------------------------|:-----------------------------------------------|
| `TextEditor`           | `Snapshot.text`, `Snapshot.cursor`     | `Snapshot` uning ichidagi `private class`      |
| `History`, `Main`      | faqat `EditorMemento` (bo'sh)          | `save()` turi `EditorMemento`                  |

Muharrirga yangi maydon (masalan, `selection`) qo'shilsa, faqat `Snapshot` va `save/restore` o'zgaradi.
`History` umuman o'zgarmaydi.

> Agar holatda **o'zgaruvchan** obyekt bo'lsa (masalan, `MutableList`), suratga uning **nusxasini** yozish
> kerak. Aks holda surat va asl obyekt bitta ro'yxatni bo'lishib qoladi. Bu
> [Prototype](../../creational/prototype/README.md)dagi *shallow vs deep copy* muammosining aynan o'zi.
> Bizning misolda `String` o'zgarmas, shuning uchun nusxa shart emas.

## 6. Qachon ishlatiladi / qachon kerak emas

**Ishlatiladi:**

- Undo/Redo: matn va grafik muharrirlar, forma qoralamalari.
- Tranzaksiyani orqaga qaytarish: amal xato bilan tugasa, oldingi holatga qaytish.
- O'yinlarda checkpoint / save game.
- Sozlamalar oynasidagi "Bekor qilish" tugmasi: oyna ochilganda holat saqlanadi, "Cancel" bosilganda tiklanadi.
- Android'da `View.onSaveInstanceState()` qaytaradigan `Parcelable` holat va Compose'dagi `rememberSaveable`
  shu g'oyaga asoslangan: ekran qayta yaratilganda holat suratdan tiklanadi.

**Kerak emas:**

- Holat juda katta va o'zgarishlar kichik (masalan, 100 MB'lik hujjatda bitta harf). Har safar to'liq surat
  olish xotirani tez to'ldiradi. Bunday holatda **Command** asosidagi undo (teskari amal) yoki diff saqlash yaxshiroq.
- Holatni tiklash shart emas yoki uni oddiy `copy()` bilan hal qilish mumkin.

## 7. Afzalliklari va kamchiliklari

| Afzalliklari                                                        | Kamchiliklari                                                         |
|:--------------------------------------------------------------------|:----------------------------------------------------------------------|
| Inkapsulyatsiya buzilmaydi: holat ichki tuzilishi yashirin           | Har bir surat xotira egallaydi; tarix cheklanmasa xotira o'sib boradi |
| Originator kodi soddalashadi: tarixni u emas, Caretaker boshqaradi  | Caretaker eski suratlarni o'chirishni (hayot siklini) o'zi boshqarishi kerak |
| Undo/Redo mantig'i bir joyda (`History`)                           | Katta holatni nusxalash sekin bo'lishi mumkin                         |
| Holatni tiklash ishonchli: kursor ham, matn ham birga qaytadi       |                                                                       |

**Kod bo'yicha eslatma:** `History`dagi steklar cheksiz o'sadi. Real muharrirda odatda limit qo'yiladi
(masalan, oxirgi 100 ta qadam). Buning uchun `undoStack.size > LIMIT` bo'lganda `removeFirst()` qilinadi.

## 8. O'xshash patternlar bilan farqi

| Pattern                                       | Farqi                                                                                                         |
|:----------------------------------------------|:--------------------------------------------------------------------------------------------------------------|
| [**Command**](../command/README.md)           | Command undo'ni **teskari amal** bilan qiladi (`AddToCart` ↔ `RemoveFromCart`). Memento esa **butun holat suratini** qaytaradi. Ular ko'pincha birga ishlatiladi: command bajarilishidan oldin memento olinadi |
| [**Prototype**](../../creational/prototype/README.md) | Prototype yangi **obyekt** yaratish uchun nusxa oladi. Memento esa o'sha obyektning o'ziga keyin **qaytish** uchun holat suratini oladi |
| [**State**](../state/README.md)               | State obyektning **xulq-atvorini** holatga qarab almashtiradi. Memento holatning **ma'lumotini** saqlab, qayta tiklaydi |
| [**Iterator**](../iterator/README.md)         | Iterator joriy aylanish joyini saqlashi mumkin. Memento bilan bu joyni saqlab, keyin davom ettirish mumkin |

## 9. Ishga tushirish

**IntelliJ IDEA:** [`editor/Main.kt`](editor/Main.kt) faylini oching va `main` yonidagi yashil ▶ tugmasini bosing.

**Terminal:**

```bash
./gradlew runPattern -PmainClass=behavioral.memento.editor.MainKt
```
