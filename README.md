# Нефилим — Minecraft 1.21.4 / NeoForge

Исходный проект управляемого робота Нефилима с моделью Blockbench и GeckoLib.

## Текущая конфигурация

- Minecraft 1.21.4
- NeoForge 21.4.137
- Java 21
- GeckoLib 4.8.5

## Реализовано

- отдельная сущность Нефилима с hitbox высотой 4 блока;
- здоровье сущности — 200 HP;
- предмет призыва и отдельная вкладка творческого режима;
- посадка игрока внутрь Нефилима по ПКМ и выход повторным ПКМ;
- исходная модель Blockbench и текстура;
- рендерер GeckoLib с масштабом модели;
- ресурсы геометрии и анимаций в каталогах Minecraft assets.

## Ресурсы модели

Рабочие ресурсы GeckoLib находятся здесь:

- `src/main/resources/assets/nefilim/geo/nefilim.geo.json`
- `src/main/resources/assets/nefilim/animations/nefilim.animation.json`
- `src/main/resources/assets/nefilim/textures/entity/nefilim.png`

Исходные файлы экспорта сохранены в `assets/`. Анимации `walk`, `head_turn`, `attack` и `jump` перенесены в GeckoLib-совместимый файл. `jump` настроена как одноразовая анимация, а не бесконечный цикл.

## Сборка

1. Установить JDK 21.
2. Открыть проект в IntelliJ IDEA как Gradle-проект.
3. Дождаться загрузки зависимостей.
4. Запустить Gradle-задачу `build`.

В репозитории добавлен GitHub Actions workflow `.github/workflows/build.yml`, который собирает проект на Java 21 и Gradle 8.10.2 при push в `main` или ветки `fix/**`, а также при pull request в `main`.

## Статус проверки

Файлы ресурсов GeckoLib и workflow добавлены в ветку `fix/geckolib-resources`. Успешная Gradle-сборка и проверка анимаций непосредственно в игре пока не подтверждены. После CI-сборки нужно устранить ошибки компиляции, если они появятся, а затем проверить отображение модели и воспроизведение клипов в Minecraft.
