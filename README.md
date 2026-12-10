# KOLYAHVH

Визуальный клиентский проект для **Minecraft Java 1.16.5 + Fabric**.

## Состав проекта

- отдельный Java/Fabric-каркас;
- ClickGUI в тёмной графитовой теме с фиолетовым акцентом;
- категории Interface, Render, World и Misc;
- настройки Boolean, Mode и Number;
- назначение клавиш для интерфейсных переключателей;
- сохранение UI-состояния в `config/kolyahvh.json`;
- открытие ClickGUI клавишей Right Shift;
- адаптивный HTML-предпросмотр для телефона в папке `prototype/`;
- интерактивные страницы Overview, ClickGUI, HUD Editor, Profiles и Appearance;
- локальное сохранение настроек и профилей в браузере.

## Важное примечание

Текущая версия сосредоточена на **оформлении и настройках интерфейса**. Элементы в реестре Java — UI-заготовки: их состояние и параметры можно переключать и сохранять, но они не выполняют игровые действия и не автоматизируют управление персонажем.

HTML-предпросмотр автономный: открой `prototype/index.html` в браузере или через Acode. Он меняет только собственный визуальный макет и не подключается к Minecraft.

## Сборка

Для сборки нужны JDK 17 и Gradle 7.6.1.

В корне проекта выполнить:

    gradle build

Готовый JAR появится в `build/libs/`. Для запуска проекта требуется Fabric Loader и Fabric API для Minecraft 1.16.5.

## Структура

- `src/main/java/dev/kolyahvh/client/gui` — внутриигровой ClickGUI;
- `src/main/java/dev/kolyahvh/client/module` — категории, UI-элементы и типы настроек;
- `src/main/java/dev/kolyahvh/client/config` — чтение и запись конфигурации;
- `src/main/resources/fabric.mod.json` — метаданные Fabric-мода;
- `prototype/` — мобильный HTML/CSS/JS-предпросмотр.

Текущая ветка оформления: `gui-foundation`.
