# AGENTS.md

## Обзор проекта

Мод для Minecraft (NeoForge) — `Animated Healthbar`. Отрисовывает анимированные полосы здоровья, голода, кислорода, брони и здоровья маунта, а также поддерживает интеграцию с AppleSkin.

## Сборка и запуск

- Сборка: `./gradlew build` (Windows: `gradlew.bat build`)
- Клиент: `./gradlew runClient`

## Правила работы с репозиторием

- Каталог `LDLib2-1.21 Исходник! Ничего не трогать!` — внешний исходник для справки, не изменять.
- Не изменять сгенерированные каталоги `.gradle/`, `build/`, `run/`.

## Карта файлов

### Корень проекта

- `build.gradle`, `settings.gradle`, `gradle.properties` — конфигурация Gradle и параметры мода.
- `gradlew`, `gradlew.bat`, `gradle/` — обёртка Gradle.
- `README.md`, `CHANGELOG.md` — документация и история изменений.
- `libs/` — локальные зависимости.

### Исходный код (`src/main/java/com/animatedhealthbar/`)

- `animatedhealthbarneo.java` — основная точка входа мода.
- `animatedhealthbarneoClient.java` — клиентская инициализация.
- `animatedhealthbarneoClientModBus.java` — обработчики событий клиентского ModBus.
- `HudConfig.java` — конфигурация HUD.

#### Совместимость (`compat/`)
- `compat/AppleSkinBridge.java` — мост интеграции с AppleSkin.
- `compat/AppleSkinDataHelper.java` — вспомогательный класс для данных AppleSkin.

#### Интерфейс (`gui/`)
- `gui/ArmorEditorScreen.java` — экран настройки отображения брони.

#### Рендеринг HUD (`renderer/`)
- `renderer/HudEventHandler.java` — перехват и обработка событий рендера HUD.
- `renderer/HudHelper.java` — общие утилиты рендеринга HUD.
- `renderer/HealthBarRenderer.java` — рендер полосы здоровья.
- `renderer/HungerBarRenderer.java` — рендер полосы голода.
- `renderer/ArmorRenderer.java` — рендер брони.
- `renderer/OxygenBarRenderer.java` — рендер полосы кислорода.
- `renderer/MountHealthRenderer.java` — рендер здоровья маунта.

### Ресурсы (`src/main/resources/` и `src/main/templates/`)

- `src/main/resources/animatedhealthbar.mixins.json` — конфигурация миксинов.
- `src/main/resources/icon.png` — иконка мода.
- `src/main/resources/assets/animatedhealthbar/lang/en_us.json`, `ru_ru.json` — файлы локализации.
- `src/main/resources/assets/animatedhealthbar/textures/gui/` — текстуры полос и иконок (`bar_bg.png`, `bar_dots.png`, `bar_fill_*.png`, `heart_icon.png`).
- `src/main/templates/META-INF/neoforge.mods.toml` — шаблон метаданных мода NeoForge.
