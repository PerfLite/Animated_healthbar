<div align="center">

# Animated Health Bar

<p>
  <a href="#english">🇬🇧 English</a> ·
  <a href="#русский">🇷🇺 Русский</a>
</p>

<p>
  <img src="https://img.shields.io/github/v/release/PerfLite/Animated_healthbar?style=flat-square" alt="release">
  <img src="https://img.shields.io/github/license/PerfLite/Animated_healthbar?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/Animated_healthbar?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/stars/PerfLite/Animated_healthbar?style=flat-square" alt="stars">
  <img src="https://img.shields.io/github/downloads/PerfLite/Animated_healthbar/total?style=flat-square" alt="downloads">
</p>

<p>
  <a href="https://modrinth.com/mod/animated-health-bar"><b>🟢 Modrinth</b></a> ·
  <a href="https://github.com/PerfLite/Animated_healthbar/releases/latest"><b>⬇️ Download / Скачать</b></a> ·
  <a href="https://github.com/PerfLite/Animated_healthbar/releases">📦 All releases / Все релизы</a>
</p>

</div>

## ⬇️ Download / Скачать

| File / Файл | Description / Описание | Link / Ссылка |
|---|---|---|
| `animatedhealthbar-1.3.0.jar` | Animated Health Bar mod for Minecraft `1.21.1` (NeoForge) · Мод Animated Health Bar для Minecraft `1.21.1` (NeoForge) | [Modrinth](https://modrinth.com/mod/animated-health-bar) · [GitHub](https://github.com/PerfLite/Animated_healthbar/releases/latest) |

> Older versions and changelogs: [Releases](https://github.com/PerfLite/Animated_healthbar/releases) ·
> Старые версии и список изменений: [Релизы](https://github.com/PerfLite/Animated_healthbar/releases)

---

## English

A NeoForge mod for Minecraft `1.21.1` that replaces vanilla health, hunger, oxygen, armor, and mount health HUD elements with smooth animated bars and a built-in drag-and-drop HUD Editor.

### Features

- **Smooth animated bars** for **HP**, **Hunger**, **Oxygen**, and **Mount Health**:
  - Crisp dark border with soft outer shadow and glossy highlight.
  - Compact scaled numbers centered above each bar.
  - Animated running dots texture (`bar_dots.png`).
  - No external UI library dependency required.
- **Effect-based HP colors**:
  - Red — normal
  - Dark gray — Wither
  - Green — Poison
  - Light blue — Freeze
  - Orange — Fire
  - Pink — Regeneration
  - Yellow — Absorption
- **Low HP pulsation** — vertical shake and red flash overlay when HP drops below `20%`.
- **Armor & Armor Toughness**:
  - Displays equipped armor slot icons (vertical or horizontal).
  - Optional **Armor Toughness** bar and scaled number above armor icons (each toggleable independently).
  - Preview visible directly inside the HUD Editor.
- **HUD Editor (`Home` key)**:
  - Real-time drag-and-drop repositioning for all bars and armor icons.
  - Independent toggles for bars, numbers, armor icons, armor layout, toughness bar, and toughness number.
  - Configurable bar width (`40–200` px) and height (`3–16` px).
  - Save, Cancel, and Reset buttons.
  - Full `EN` / `RU` localization.
- **Vanilla compatibility**:
  - Automatically hidden in Creative / Spectator modes.
  - Supports offsets for vanilla HUD elements when custom bars are disabled.

### Requirements

| Dependency | Version |
|---|---|
| Minecraft | `1.21.1` |
| NeoForge | `21.1.216+` |

### Build

```bash
./gradlew build
```

---

## Русский

Мод для Minecraft `1.21.1` (NeoForge), заменяющий ванильные индикаторы здоровья, голода, кислорода, брони и здоровья маунта на плавные анимированные полосы со встроенным drag-and-drop редактором HUD.

### Возможности

- **Плавные анимированные полосы** для **HP**, **Голода**, **Кислорода** и **HP маунта**:
  - Чёткая тёмная рамка с мягкой внешней тенью и глянцевым бликом.
  - Компактные числа по центру над каждой полосой.
  - Анимированная текстура бегущих точек (`bar_dots.png`).
  - Без зависимости от сторонних UI-библиотек.
- **Цвет полосы HP по эффектам**:
  - Красный — обычно
  - Тёмно-серый — Иссушение (Wither)
  - Зелёный — Отравление (Poison)
  - Голубой — Замерзание (Freeze)
  - Оранжевый — Огонь (Fire)
  - Розовый — Регенерация (Regeneration)
  - Жёлтый — Поглощение (Absorption)
- **Пульсация при низком HP** — вертикальная тряска и красная вспышка при здоровье ниже `20%`.
- **Броня и твёрдость брони (Armor Toughness)**:
  - Отображение иконок надетой брони (вертикально или горизонтально).
  - Отдельная полоса и масштабируемое число **твёрдости брони** над иконками (полосу и число можно включать/выключать независимо).
  - Превью отображается прямо в редакторе HUD.
- **Редактор HUD (клавиша `Home`)**:
  - Перетаскивание всех полос и иконок брони в реальном времени.
  - Независимые переключатели для полос, чисел, брони, ориентации и твёрдости.
  - Настройка ширины (`40–200` px) и высоты (`3–16` px) полосок.
  - Кнопки «Сохранить», «Отмена» и «Сбросить».
  - Полная локализация (`EN` / `RU`).
- **Совместимость**:
  - Автоматически скрывается в режимах Творчество / Наблюдатель.
  - Поддержка сдвига ванильных элементов, если кастомные полосы выключены.

### Требования

| Зависимость | Версия |
|---|---|
| Minecraft | `1.21.1` |
| NeoForge | `21.1.216+` |

### Сборка

```bash
./gradlew build
```

## License / Лицензия

All Rights Reserved
