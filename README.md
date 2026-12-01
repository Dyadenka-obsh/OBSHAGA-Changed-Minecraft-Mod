<p align="right">
  <strong>English</strong> | <a href="README.ru.md">Русский</a>
</p>

<p align="center">
  <img src="src/main/resources/icon@400.png" alt="Changed Mod Logo" width="200"><br>
  <h1>changed-port-0.15.7</h1>
  <strong>Unofficial NeoForge 1.21.1 Fan Port by OBSHAGA Project Contributors</strong>
</p>

<p align="center">
  <strong>Original Mod (Forge 1.20.1) by LtxProgrammer:</strong>
  <a href="https://github.com/LtxProgrammer/Changed-Minecraft-Mod">GitHub</a> ·
  <a href="https://modrinth.com/mod/changed-minecraft-mod">Modrinth</a> ·
  <a href="https://www.curseforge.com/minecraft/mc-mods/changed-minecraft-mod">CurseForge</a> ·
  <a href="https://discord.com/invite/MpynqpRN6p">Discord</a> ·
  <a href="https://www.patreon.com/ltxprogrammer">Patreon</a>
</p>

---

> [!IMPORTANT]
> **Unofficial Fan Port Notice:**
> This project (**changed-port-0.15.7**) is an **unofficial (fan-made) port** of [**Changed: Minecraft Mod** (`0.15.7`)](https://github.com/LtxProgrammer/Changed-Minecraft-Mod) from **Minecraft 1.20.1 (Forge)** to **Minecraft 1.21.1 (NeoForge)**, maintained by **OBSHAGA Project Contributors**.
>
> This is **not** a brand-new or independent mod — all original content, gameplay mechanics, assets, and design belong to **LtxProgrammer** and the original contributors (inspired by DragonSnow's *Changed*).
>
> **All questions, suggestions, and requests regarding adding new features or content should be sent to the author of the original repository:** [LtxProgrammer/Changed-Minecraft-Mod](https://github.com/LtxProgrammer/Changed-Minecraft-Mod).
> Please report bugs, crashes, or compatibility issues **specific to this 1.21.1 NeoForge port** on [our issue tracker](https://github.com/Dyadenka-obsh/OBSHAGA-Changed-Minecraft-Mod/issues) rather than the upstream author's tracker.

This repository holds the source code for **changed-port-0.15.7**, porting the `v0.15.7` codebase of *Changed: Minecraft Mod* to **Minecraft 1.21.1** (`NeoForge 21.1.267`, **Java 21**).
To preserve compatibility with existing registries, resources, datapacks, and world data, the internal `modId` remains `changed`.

## Requirements & Compatibility

- **Minecraft:** `1.21.1`
- **NeoForge:** `21.1.267`+
- **Java:** `21` (JDK 21)

Optional compatibility mixins (`changed.compatibility.mixins.json`) are managed by `ChangedMixinPlugin` and activate automatically when compatible mods are present:
- **Sodium** (`mc1.21.1-0.8.14-beta.2-neoforge`)
- **Curios** (`9.6.1+1.21.1`)
- **Create** (`6.0.10+mc1.21.1`)

> Note: `libs/` contains `compileOnly` artifacts extracted from Sodium (`sodium-mod.jar`, `fabric-block-view-api-v2-1.0.10+9afaaf8c19.jar`, `fabric-rendering-data-attachment-v1-0.3.48+73761d2e19.jar`) required to compile compatibility mixins.

## How can I help?

Contributions focused on **NeoForge 1.21.1 compatibility, port bugfixes, rendering parity, and translations** are welcome via pull requests:
- Textures and models are kept in `src/main/resources/assets/changed`
- Data packs (loot tables, recipes, tags, advancements) are in `src/main/resources/data/changed`
- Java code is in `src/main/java/net/ltxprogrammer/changed`

If you want to propose **new gameplay features, creatures, items, or lore additions**, please direct those suggestions to the [original repository](https://github.com/LtxProgrammer/Changed-Minecraft-Mod) rather than this port.

## Expectation of Quality

- Keep translation files organized (reference `src/main/resources/assets/changed/lang/en_us.json` for key order and layout).
- Code should be efficient, clean, and handle client/server distribution boundaries properly.
- Code comments (if any) and port issue descriptions should be written clearly in English (or include clear reproduction logs).
- Keep asset and behavior parity with upstream *Changed: Minecraft Mod* `0.15.7`.

## How can I make my own extension mod?

Please refer to the original [Changed Wiki](https://github.com/LtxProgrammer/Changed-Minecraft-Mod/wiki) for core API concepts and design tutorials (noting NeoForge 1.21.1 API differences such as `DataComponents` and NeoForge registries/events, while `modId` remains `changed`).

## How can I compile the mod?

Assuming you have **JDK 21** configured:
- Clone the repository and enter it:
  ```bash
  git clone https://github.com/Dyadenka-obsh/OBSHAGA-Changed-Minecraft-Mod.git
  cd OBSHAGA-Changed-Minecraft-Mod
  ```
- Run Gradle build:
  - Linux / macOS: `./gradlew build`
  - Windows: `gradlew build` (or run Gradle 9.2.1 directly against `build.gradle`)
- Once completed, find the compiled jar at `build/libs/changed-port-0.15.7.jar`.

Useful development runs:
```powershell
# Launch dev client
./gradlew runClient

# Launch dev server (set eula=true in run/eula.txt after first run)
./gradlew runServer
```

## Credits & License

- **1.21.1 NeoForge Port:** **OBSHAGA Project Contributors**
- **Original Mod (*Changed: Minecraft Mod*):** **LtxProgrammer** and [original contributors](https://github.com/LtxProgrammer/Changed-Minecraft-Mod/graphs/contributors) (also listed in [neoforge.mods.toml](src/main/resources/META-INF/neoforge.mods.toml) and [_CREDITS.txt](src/main/resources/assets/changed/textures/_CREDITS.txt))
- **Inspired by:** DragonSnow's *Changed*
- **License:** [MIT License](LICENSE.txt)
