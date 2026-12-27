<div align="center">

<img src="assets/banner.svg" alt="Animated Health Bar" width="100%">

<p>
  <a href="#english">🇬🇧 English</a> ·
  <a href="#русский">🇷🇺 Русский</a>
</p>

<p>
  <img src="https://img.shields.io/github/license/PerfLite/Animated_healthbar?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/Animated_healthbar?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/Animated_healthbar?style=flat-square" alt="stars">
</p>

<p>
  <a href="https://modrinth.com/mod/animated-health-bar"><img src="https://img.shields.io/modrinth/dt/animated-health-bar?style=flat-square&logo=modrinth&label=downloads&color=00AF5C" alt="Modrinth downloads"></a>
  <a href="https://www.curseforge.com/projects/1549696"><img src="https://img.shields.io/curseforge/dt/1549696?style=flat-square&logo=curseforge&label=downloads&color=F16436" alt="CurseForge downloads"></a>
</p>

</div>

## ⬇️ Download / Скачать

| File / Файл | Description / Описание | Link / Ссылка |
|---|---|---|
| `animatedhealthbar-fabric-1.4.2.jar` | Animated Health Bar mod for Minecraft `26.4 / 26.4.1` (Fabric) · Мод Animated Health Bar для Minecraft `26.4 / 26.4.1` (Fabric) | [Modrinth](https://modrinth.com/mod/animated-health-bar) · [CurseForge](https://www.curseforge.com/projects/1549696) |

---

## English

A Fabric mod for Minecraft `1.21.1` that replaces vanilla health, hunger, oxygen, armor, mount health, and experience HUD elements with smooth animated rounded glossy bars and a built-in drag-and-drop HUD Editor.

### Features

- **Smooth animated rounded glossy bars** for **HP**, **Hunger**, **Oxygen**, **Mount Health**, and **Experience (XP)**:
  - 3-slice rounded pill textures with crisp dark border, soft outer shadow, and glossy highlight.
  - Compact scaled numbers centered above each bar.
  - Smooth circular running sparkle dots (`dot_circle.png`) on HP, Hunger, Mount Health, and Oxygen bars.
  - No external UI library dependency required.
- **Effect-based HP colors & DoT forecast**:
  - Red — normal · Purple — Wither · Green — Poison · Light blue — Freeze · Orange — Fire · Pink — Regeneration · Yellow — Absorption.
  - Pulsing damage forecast showing how much HP Poison or Wither will drain.
- **Low HP pulsation** — vertical shake and red flash overlay when HP drops below `20%`.
- **Held-food restore preview** — pulsing golden preview on the Hunger bar when holding food.
- **Animated XP bar** — smooth level-based color gradient (`0` green → `15` teal → `30` blue → `50` violet → `60+` gold); automatically hidden on jumpable mounts so the horse jump meter stays visible.
- **Armor & Armor Toughness**:
  - Displays equipped armor slot icons (vertical or horizontal).
  - Optional **Armor Toughness** bar and scaled number above armor icons (each toggleable independently).
- **HUD Editor (`Home` key)**:
  - Real-time drag-and-drop repositioning for all bars and armor icons.
  - Independent toggles for bars, numbers, armor icons, toughness, food preview, and XP bar.
  - Configurable bar width (`40–200` px) and height (`3–16` px).
  - Save, Cancel, and Reset buttons with full `EN` / `RU` localization.
- **Vanilla-faithful behavior**:
  - Hunger bar hides while riding a living mount, and Mount Health takes its slot.
  - Automatically hidden in Creative / Spectator modes.

### Requirements

| Dependency | Version |
|---|---|
| Minecraft | `1.21.1` |
| Fabric Loader | `0.16.10+` |
| Fabric API | Required (`0.116.1+1.21.1`) |

### Build

```bash
./gradlew build
```

---

## Русский

Мод для Minecraft `1.21.1` (Fabric), заменяющий ванильные индикаторы здоровья, голода, кислорода, брони, здоровья маунта и опыта на плавные округлые глянцевые анимированные полосы со встроенным drag-and-drop редактором HUD.

### Возможности

- **Плавные округлые глянцевые полосы** для **HP**, **Голода**, **Кислорода**, **HP маунта** и **Опыта (XP)**:
  - 3-slice округлые текстуры с чёткой тёмной рамкой, мягкой тенью и глянцевым бликом.
  - Компактные числа по центру над каждой полосой.
  - Плавные круглые бегущие точки (`dot_circle.png`) на полосах HP, Голода, HP маунта и Кислорода.
  - Без зависимости от сторонних UI-библиотек.
- **Цвет полосы HP по эффектам и прогноз урона**:
  - Красный — обычно · Фиолетовый — Иссушение (Wither) · Зелёный — Отравление (Poison) · Голубой — Замерзание (Freeze) · Оранжевый — Огонь (Fire) · Розовый — Регенерация (Regeneration) · Жёлтый — Поглощение (Absorption).
  - Пульсирующий прогноз урона от Poison и Wither.
- **Пульсация при низком HP** — вертикальная тряска и красная вспышка при здоровье ниже `20%`.
- **Предпросмотр еды в руке** — пульсирующая золотая полоска восстановления на шкале голода.
- **Анимированная полоса опыта (XP)** — плавный градиент по уровню (`0` зелёный → `15` бирюзовый → `30` синий → `50` фиолетовый → `60+` золотой); автоматически скрывается на прыгающих маунтах, чтобы была видна полоска прыжка лошади.
- **Броня и твёрдость брони (Armor Toughness)**:
  - Отображение иконок надетой брони (вертикально или горизонтально).
  - Отдельная полоса и масштабируемое число **твёрдости брони** над иконками (независимые переключатели).
- **Редактор HUD (клавиша `Home`)**:
  - Перетаскивание всех полос и иконок брони в реальном времени.
  - Независимые переключатели для полос, чисел, брони, твёрдости, предпросмотра еды и полосы опыта.
  - Настройка ширины (`40–200` px) и высоты (`3–16` px) полосок.
  - Кнопки «Сохранить», «Отмена» и «Сбросить», полная локализация (`EN` / `RU`).
- **Ванильное поведение**:
  - Полоска голода скрывается на живом маунте, а полоска HP маунта встаёт на её место.
  - Автоматически скрывается в режимах Творчество / Наблюдатель.

### Требования

| Зависимость | Версия |
|---|---|
| Minecraft | `1.21.1` |
| Fabric Loader | `0.16.10+` |
| Fabric API | Обязательно (`0.116.1+1.21.1`) |

### Сборка

```bash
./gradlew build
```

## License / Лицензия

MIT
