# Behavioral patternlar (xulq-atvor patternlari)

**Behavioral** patternlar obyektlar **o'zaro qanday muloqot qilishi** va mas'uliyat ular orasida qanday
taqsimlanishi haqida. Ular "kim kimni chaqiradi", "xabar kimga boradi", "algoritmni kim tanlaydi" degan
savollarga javob beradi. Maqsad: obyektlar bir-biriga kamroq bog'lansin (**loose coupling**) va xulq-atvorni
o'zgartirish uchun mavjud kodni buzish shart bo'lmasin.

[← Bosh sahifa](../../README.md)

## Patternlar

| Pattern                                              | Misol(lar)                                         | Bir jumlada                                                            |
|:-----------------------------------------------------|:---------------------------------------------------|:-----------------------------------------------------------------------|
| [**Chain of Responsibility**](cor/README.md)         | `auth`, `support_system`                           | So'rov handlerlar zanjiri bo'ylab uzatiladi, har biri hal qiladi yoki keyingisiga beradi |
| [**Command**](command/README.md)                     | `smart_home`, `cart_example`                       | Amal (so'rov) alohida obyektga aylantiriladi: tugma uni faqat "bajaradi" |
| [**Interpreter**](interpret/README.md)               | `vacancy`                                          | Qoidalar (`IT AND Remote AND salary ≥ X`) obyektlar daraxti sifatida hisoblanadi |
| [**Iterator**](iterator/README.md)                   | `music_player`                                     | To'plamning ichki tuzilishini ochmasdan elementlarni ketma-ket olish   |
| [**Mediator**](mediator/README.md)                   | `chat`, `chat_task`, `ui_components`               | Obyektlar bir-biriga emas, markaziy vositachiga murojaat qiladi       |
| [**Memento**](memento/README.md)                     | `editor`                                           | Holat surati olinadi va keyin aynan shu holatga qaytiladi (undo/redo) |
| [**Observer**](observer/README.md)                   | job site, `task`                                   | Obyekt o'zgarsa, barcha obunachilar avtomatik xabar oladi             |
| [**State**](state/README.md)                         | `Human`, `task` (Order)                            | Xulq-atvor obyektning joriy holatiga qarab almashadi                  |
| [**Strategy**](strategy/README.md)                   | `taxi`                                             | Algoritm (tarif) alohida obyekt: runtime'da almashtiriladi            |
| [**Visitor**](visitor/README.md)                     | `shop`                                             | Klasslarga tegmasdan ular ustida yangi amallar qo'shiladi             |

## Qaysi patternni tanlash kerak?

![Behavioral: qaysi patternni tanlash](../../assets/behavioral/behavioral-choose-flow.png)

## Muloqot shakliga ko'ra guruhlash

| Muloqot shakli                       | Patternlar                         | Izoh                                                                 |
|:-------------------------------------|:-----------------------------------|:---------------------------------------------------------------------|
| **Yuboruvchi → bitta qabul qiluvchi** | Command                            | Amal aniq bir receiver'ga yo'naltirilgan                            |
| **Yuboruvchi → zanjir**              | Chain of Responsibility            | Kim hal qilishi oldindan noma'lum                                    |
| **Bitta → ko'pchilik**               | Observer                           | Obunachilar soni va turi istalgancha                                 |
| **Ko'pchilik ↔ markaz**              | Mediator                           | Obyektlar bir-birini bilmaydi, faqat vositachini biladi             |
| **Almashtiriladigan xulq-atvor**     | Strategy, State                    | Strategy'ni Client tanlaydi, State o'zini o'zi almashtiradi          |
| **Tuzilma ustida ishlash**           | Iterator, Visitor, Interpreter     | Aylanib chiqish, turiga mos amal, ifodani hisoblash                  |
| **Vaqt bo'yicha holat**              | Memento                            | O'tmishdagi holatga qaytish                                          |

## Tez-tez chalkashtiriladigan juftliklar

| Juftlik                    | Farqi                                                                                                         |
|:---------------------------|:--------------------------------------------------------------------------------------------------------------|
| **Strategy vs State**      | Ikkalasida ham Context ishni almashtiriladigan obyektga topshiradi. Strategy'da strategiyalar mustaqil va **Client** ularni tanlaydi (`TaxiOrder.changeTariff`). State'da holatlar bir-birini biladi va **o'zlari** keyingi holatni qaytaradi (`Created.next() = Paid()`) |
| **Command vs CoR**         | Command: 1 ga 1, amal har doim bajariladi, undo/navbat/log uchun qulay. CoR: 1 dan N gacha, so'rov istalgan bosqichda to'xtashi mumkin (OkHttp interceptor, middleware) |
| **Mediator vs Observer**   | Observer'da obunachilar bir-biridan bexabar, xabar bir tomonga ketadi. Mediator'da vositachi obyektlar o'rtasidagi **ikki tomonlama** muloqotni boshqaradi (chat'da Observer'ga o'xshash `SharedFlow` ham ishlatilgan) |
| **Memento vs Command undo** | Memento butun holat suratini saqlaydi va qaytaradi. Command esa teskari amalni bajaradi (`AddToCart` ↔ `RemoveFromCart`) |
| **Visitor vs Iterator**    | Iterator elementlarni **aylanib chiqadi**. Visitor har bir elementda **uning turiga mos amal** bajaradi       |
| **Interpreter vs Composite** | Interpreter'ning ifoda daraxti tuzilishi jihatidan Composite. Farqi: maqsad daraxt qurish emas, uni **hisoblash** (`interpret()`) |

## O'rganish tartibi (tavsiya)

1. **Strategy**: eng sodda va eng ko'p ishlatiladigan pattern, qolganlarini tushunishga asos bo'ladi.
2. **Observer**: Android/Kotlin'da `Flow`, `LiveData`, listener'larning asosi.
3. **Command**, keyin **Chain of Responsibility**: so'rovni obyekt qilish va uni uzatish.
4. **State**: Strategy bilan solishtirib o'rganing.
5. **Iterator**, **Mediator**, **Memento**.
6. **Visitor** va **Interpreter**: eng murakkablari, oxirida.

## Ishga tushirish

Har bir pattern README'sining oxirida aniq buyruq bor. Umumiy shakli:

```bash
./gradlew runPattern -PmainClass=behavioral.<pattern>.<misol>.MainKt
```
