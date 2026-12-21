# assets: diagrammalar

Loyihadagi barcha rasmlar shu papkada, pattern turkumi bo'yicha guruhlangan.

```
assets/
├── overview-mindmap.mmd/.png      # bosh README'dagi umumiy xarita
├── creational/                    # creational patternlar diagrammalari
├── structural/                    # structural patternlar diagrammalari
├── behavioral/                    # behavioral patternlar diagrammalari
├── config/mermaid.json            # umumiy uslub: shrift, ranglar
└── render-diagrams.sh             # .mmd -> .png
```

## Nomlash qoidasi

`<pattern>[-<misol>]-<tur>.<kengaytma>`

| Tur          | Ma'nosi                                          | Misol                                  |
|:-------------|:-------------------------------------------------|:---------------------------------------|
| `class`      | Klass diagrammasi (haqiqiy klass va metod nomlari) | `strategy-class.png`                 |
| `sequence`   | Ketma-ketlik diagrammasi (kim kimni chaqiradi)   | `memento-editor-sequence.png`          |
| `flow`       | Oqim / tanlash sxemasi                           | `behavioral-choose-flow.png`           |
| `state`      | Holatlar diagrammasi                             | `state-order-state.png`                |
| `object`     | Obyektlar diagrammasi (xotiradagi ko'rinish)     | `flyweight-minecraft-object.png`       |
| `intellij`   | IntelliJ IDEA'dan olingan UML skrinshot          | `adapter-payment-intellij.png`         |

Har bir `.png` yonida xuddi shu nomli `.mmd` (Mermaid) manba fayli turadi. `intellij` rasmlari bundan mustasno:
ular IDE'dan olingan skrinshotlar.

## Diagrammani o'zgartirish va qayta yaratish

1. `.mmd` faylni tahrirlang ([Mermaid sintaksisi](https://mermaid.js.org/syntax/classDiagram.html)).
2. PNG'ni qayta yarating:

```bash
./assets/render-diagrams.sh                                        # barcha .mmd fayllar
./assets/render-diagrams.sh assets/behavioral/strategy-class.mmd   # faqat bittasi
```

Skript `npx @mermaid-js/mermaid-cli` dan foydalanadi (Node.js kerak). macOS'da o'rnatilgan Google Chrome
avtomatik ishlatiladi. Boshqa joyda `CHROME_PATH` o'zgaruvchisi bilan brauzer yo'lini bering, aks holda
puppeteer Chromium'ni o'zi yuklab oladi.

## Ranglar

Klass diagrammalarida rang klassning **rolini** bildiradi. Ranglar `style` qatorlari bilan beriladi:

| Rang      | Rol                                                                    | `style`                                                                 |
|:----------|:-----------------------------------------------------------------------|:------------------------------------------------------------------------|
| sariq     | Client (`Main`)                                                        | `fill:#FEF3C7,stroke:#D97706,stroke-width:2px,color:#451A03`            |
| yashil    | Markaziy rol: Context, Mediator, Facade, Invoker, Director, Caretaker  | `fill:#DCFCE7,stroke:#16A34A,stroke-width:2px,color:#052E16`            |
| ko'k      | Abstraksiya: `interface`, `abstract class`                             | `fill:#EEF2FF,stroke:#4F46E5,stroke-width:2px,color:#1E1B4B`            |
| oq        | Aniq (concrete) implementatsiya                                        | `fill:#FFFFFF,stroke:#64748B,stroke-width:1.5px,color:#0F172A`          |
| kulrang   | Ma'lumot modeli: `data class`, `enum`                                  | `fill:#F1F5F9,stroke:#94A3B8,stroke-width:1.5px,color:#334155`          |
