# KOLYAHVH

Клиентский проект для **Minecraft Java 1.16.5 + Fabric**.

## Что уже добавлено

- отдельный Java/Fabric-каркас;
- ClickGUI в тёмной фиолетовой теме;
- категории Combat, Movement, Player, Render, World и Misc;
- ЛКМ по модулю — переключить состояние;
- ПКМ по модулю — открыть его настройки;
- Boolean, Mode и Number-настройки;
- перетаскиваемые слайдеры;
- назначение клавиши модулю через строку Key;
- сохранение состояния и настроек в файле config/kolyahvh.json;
- Right Shift — открыть ClickGUI.

**Важно:** на этом этапе элементы модулей являются интерфейсными настройками-заготовками. Они сохраняются в конфигурацию, но ещё не выполняют игровые действия.

## Сборка

Для сборки нужны JDK 17 или новее и Gradle 7.6.1.

В корне проекта выполнить:

    gradle build

Готовый JAR появится в build/libs/. Для запуска нужна установка Fabric Loader 0.14.21 для Minecraft 1.16.5 и Fabric API.

## Структура

- src/main/java/dev/kolyahvh/client/gui — ClickGUI;
- src/main/java/dev/kolyahvh/client/module — категории, модули и типы настроек;
- src/main/java/dev/kolyahvh/client/config — чтение и запись конфигурации;
- src/main/resources/fabric.mod.json — метаданные Fabric-мода.

Исходный HTML-макет остаётся в prototype/.

Текущая ветка разработки: `gui-foundation`.
