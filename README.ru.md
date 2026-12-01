<p align="right">
  <a href="README.md">English</a> | <strong>Русский</strong>
</p>

<p align="center">
  <img src="src/main/resources/icon@400.png" alt="Логотип Changed" width="200"><br>
  <h1>changed-port-0.15.7</h1>
  <strong>Неофициальный фанатский порт на NeoForge 1.21.1 от OBSHAGA Project Contributors</strong>
</p>

<p align="center">
  <strong>Оригинальный мод (Forge 1.20.1) от LtxProgrammer:</strong>
  <a href="https://github.com/LtxProgrammer/Changed-Minecraft-Mod">GitHub</a> ·
  <a href="https://modrinth.com/mod/changed-minecraft-mod">Modrinth</a> ·
  <a href="https://www.curseforge.com/minecraft/mc-mods/changed-minecraft-mod">CurseForge</a> ·
  <a href="https://discord.com/invite/MpynqpRN6p">Discord</a> ·
  <a href="https://www.patreon.com/ltxprogrammer">Patreon</a>
</p>

---

> [!IMPORTANT]
> **Примечание о неофициальном (фанатском) статусе порта:**
> Проект **changed-port-0.15.7** является **неофициальным (фанатским) портом** модификации [**Changed: Minecraft Mod** (`0.15.7`)](https://github.com/LtxProgrammer/Changed-Minecraft-Mod) с **Minecraft 1.20.1 (Forge)** на **Minecraft 1.21.1 (NeoForge)**, подготовленным командой **OBSHAGA Project Contributors**.
>
> Это **не новый самостоятельный мод** — оригинальный контент, игровые механики, ассеты и задумка принадлежат **LtxProgrammer** и контрибьюторам оригинала (вдохновлено игрой *Changed* от DragonSnow).
>
> **Все вопросы и предложения, связанные с добавлением новых фишек и контента, следует направлять автору оригинального репозитория:** [LtxProgrammer/Changed-Minecraft-Mod](https://github.com/LtxProgrammer/Changed-Minecraft-Mod).
> Ошибки, вылеты и проблемы совместимости, **связанные именно с этим портом на NeoForge 1.21.1**, сообщайте в [наш трекер проблем](https://github.com/Dyadenka-obsh/OBSHAGA-Changed-Minecraft-Mod/issues), не беспокоя автора оригинала.

В этом репозитории находится исходный код **changed-port-0.15.7** — порта кодовой базы `v0.15.7` мода *Changed: Minecraft Mod* на **Minecraft 1.21.1** (`NeoForge 21.1.267`, **Java 21**).
Для сохранения совместимости реестров, ресурсов, датапаков и миров внутренний `modId` оставлен прежним (`changed`).

## Требования и совместимость

- **Minecraft:** `1.21.1`
- **NeoForge:** `21.1.267`+
- **Java:** `21` (JDK 21)

Миксины совместимости (`changed.compatibility.mixins.json`) управляются через `ChangedMixinPlugin` и включаются автоматически при наличии поддерживаемых модов:
- **Sodium** (`mc1.21.1-0.8.14-beta.2-neoforge`)
- **Curios** (`9.6.1+1.21.1`)
- **Create** (`6.0.10+mc1.21.1`)

> В папке `libs/` размещены `compileOnly`-артефакты, извлечённые из Sodium (`sodium-mod.jar`, `fabric-block-view-api-v2-1.0.10+9afaaf8c19.jar`, `fabric-rendering-data-attachment-v1-0.3.48+73761d2e19.jar`), необходимые для компиляции миксинов совместимости.

## Как помочь проекту?

Мы приветствуем помощь, направленную на **совместимость с NeoForge 1.21.1, исправление багов порта, паритет рендера/текстур и переводы**:
- Текстуры, модели и локализации: `src/main/resources/assets/changed`
- Датапаки (таблицы лута, рецепты, теги, достижения): `src/main/resources/data/changed`
- Исходный код на Java: `src/main/java/net/ltxprogrammer/changed`

Если вы хотите предложить **новые игровые функции, сущностей или предметы**, пожалуйста, обращайтесь напрямую в [оригинальный репозиторий](https://github.com/LtxProgrammer/Changed-Minecraft-Mod).

## Требования к качеству

- Соблюдайте структуру файлов локализации (ориентируйтесь на порядок ключей в `src/main/resources/assets/changed/lang/en_us.json`).
- Код должен быть аккуратным и корректно учитывать разделение клиентской и серверной сторон (клиент/выделенный сервер).
- Сохраняйте паритет поведения, текстур и ресурсов с оригинальной версией *Changed: Minecraft Mod* `0.15.7`.

## Создание аддонов

Документация по устройству API доступна в [оригинальной Wiki](https://github.com/LtxProgrammer/Changed-Minecraft-Mod/wiki) (учитывайте изменения NeoForge 1.21.1 — в частности `DataComponents` и новые события/реестры, при этом `modId` мода остаётся `changed`).

## Сборка и запуск

При наличии установленного **JDK 21**:
- Клонируйте репозиторий и перейдите в папку проекта:
  ```bash
  git clone https://github.com/Dyadenka-obsh/OBSHAGA-Changed-Minecraft-Mod.git
  cd OBSHAGA-Changed-Minecraft-Mod
  ```
- Запустите сборку:
  - Linux / macOS: `./gradlew build`
  - Windows: `gradlew build` (или запуск через локальный Gradle 9.2.1)
- Готовый архив мода будет создан по пути `build/libs/changed-port-0.15.7.jar`.

Полезные команды для разработки:
```powershell
# Запуск клиента
.\gradlew runClient

# Запуск выделенного сервера (при первом запуске требуется run/eula.txt с eula=true)
.\gradlew runServer
```

## Авторство и лицензия

- **Порт на NeoForge 1.21.1:** **OBSHAGA Project Contributors**
- **Оригинальный мод (*Changed: Minecraft Mod*):** **LtxProgrammer** и [контрибьюторы оригинала](https://github.com/LtxProgrammer/Changed-Minecraft-Mod/graphs/contributors) (см. также [neoforge.mods.toml](src/main/resources/META-INF/neoforge.mods.toml) и [_CREDITS.txt](src/main/resources/assets/changed/textures/_CREDITS.txt))
- **Вдохновлено:** игрой *Changed* от DragonSnow
- **Лицензия:** [MIT License](LICENSE.txt)
