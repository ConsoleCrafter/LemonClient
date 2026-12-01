# LemonClient 1.12.2 — Cleaned Build (by ConsoleCrafter)

A de-malwared, comment-free, buildable source tree and runnable Forge mod jar for
**LemonClient 1.12.2**.

* Minecraft: **1.12.2**
* Forge: **14.23.5.2838**
* Java: **8** (required)
* Mod version: **0.0.9**
* Output jar: `dist/lemonclient-0.0.9-clean.jar`

---

## 1. What was cleaned

The original distribution contained a hidden "verification" backdoor in
`com.lemonclient.api.util.verify`, wired into `LemonClient` at client startup.

| Removed | Behaviour in the original jar |
| --- | --- |
| `verify.Manager` | On startup, posts your Minecraft username and hardware ID (HWID) to a remote Discord webhook. |
| `verify.FrameUtil` | Runs OS commands, including `shutdown -s -f -t 0` (forced system shutdown). |
| `verify.UUID`, `verify.NetworkUtil`, `verify.Builder`, `verify.Util` | HTTP/JSON plumbing used by the reporting and remote-command path. |
| `verify.HWIDUtil` | Hardware fingerprinting used for the exfiltration. |
| `verify.Nigger`, `verify.End`, `verify.NoStackTraceThrowable` | Supporting classes for the same payload. |

The whole package, its imports, and every call site in `LemonClient` were deleted.
The build no longer references the removed classes, and the shipped jar contains no
`com/lemonclient/api/util/verify/` entries.

Additionally:

* Every comment (`//` and `/* */`) was stripped from all 574 `.java` files.
* Decompiler artifacts were repaired so the tree compiles (bad imports, broken
  ternaries, missing initialisers, malformed switch fragments, missing `default`
  interface methods, raw-type generics, and similar).
* The mixin refmap was rebuilt so mixin targets resolve on a production
  (obfuscated) client, including `@Shadow`/`@Accessor` members that are written in
  SRG names.

* Branding: the mod list entry now lists `ConsoleCrafter` as author and the
  description reads "Cleaned by ConsoleCrafter"; the game window title ends with
  `| Cleaned by ConsoleCrafter`.
* Stability: `MixinRenderLivingBase` no longer injects a constructor body that
  Mixin cannot merge (`Cannot handle FLOAD opcode ... in class initialiser`), and
  the shutdown/crash hooks tolerate a not-yet-initialised module manager.

> Note: this is a client-side utility mod (cheat client). Only run it on servers
> where such mods are permitted.

---

## 2. Requirements

* A legitimate **Minecraft 1.12.2** installation with the official launcher.
* **Forge 1.12.2 — 14.23.5.2838** (or a compatible 14.23.5.xxxx build).
* **Java 8** (the mod is compiled for Java 8; Java 9+ is not supported by
  Forge 1.12.2).

---

## 3. Installation (players)

1. Install Forge 1.12.2:
   * Download the Forge **1.12.2 — 14.23.5.2838** installer from
     <https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html>.
   * Run the installer, choose **Install client**, and let it finish.
2. Start the Minecraft launcher once and select the new
   **forge-1.12.2-14.23.5.2838** profile, then close the game.
3. Open your `.minecraft` folder:
   * Windows: `%appdata%\.minecraft`
   * macOS: `~/Library/Application Support/minecraft`
   * Linux: `~/.minecraft`
4. Create the folder `mods` inside `.minecraft` if it does not exist.
5. Copy **`lemonclient-0.0.9-clean.jar`** into `.minecraft/mods`.
   * Do not rename the jar and do not extract it.
   * Remove any older LemonClient jar from `mods` first.
6. Launch the **forge-1.12.2-14.23.5.2838** profile.
7. In game, open the ClickGUI with **P** (LWJGL key 25) or **Right Shift**
   (LWJGL key 54). Right Shift only fires while no other screen is open, so it
   does not trigger while typing in chat. Close the GUI with **ESC**. The bind
   can be changed in `LemonClient/Main/Bind.json` (`"ClickGUI": 25`).

If the game crashes on startup, check `logs/latest.log`; the most common causes are
a second copy of the mod in `mods`, a wrong Forge version, or Java 9+ being used.

---

## 4. Building from source

The build uses ForgeGradle 2.3 and Gradle 4.10.3, which require JDK 8.

```bash
export JAVA_HOME=/path/to/jdk8
export PATH="$JAVA_HOME/bin:$PATH"

cd Neu/Cleaned
gradle build
```

Outputs:

* `build/libs/lemonclient-0.0.9-clean.jar` — shaded, ready-to-use mod jar
  (also copied to `dist/`).
* `build/libs/lemonclient-0.0.9.jar` — plain (non-shaded) jar.

`gradle build` performs a full pipeline: SRG minecraft jar generation, Forge
deobfuscation, mixin annotation processing, compilation, and shadow packaging.

### Project layout

```
Neu/Cleaned
├── build.gradle                     ForgeGradle + shadow configuration
├── gradle/Remap.java                small SRG remapper used by the build
├── src/main/java                    all sources (574 files, no comments)
│   ├── com/lemonclient/             client, modules, mixins, API
│   ├── com/lukflug/panelstudio/     ClickGUI framework
│   ├── me/zero/alpine/              event bus
│   ├── org/json/simple/             JSON library
│   └── shaded/                      shaded dependencies
├── src/main/resources
│   ├── mixins.lemonclient.json      mixin configuration
│   ├── mixins.lemonclient.refmap.json  remap table (MCP + SRG -> notch)
│   ├── META-INF/lemonclient_at.cfg  access transformer
│   └── assets/lemonclient/          icons and shaders
└── dist/lemonclient-0.0.9-clean.jar prebuilt jar
```

### Troubleshooting the build

* **`Unsupported class file major version`** — you are not on JDK 8. Point
  `JAVA_HOME` at a JDK 8 installation.
* **`forgeBin jar not found`** — the ForgeGradle cache is empty. Run
  `gradle setupDecompWorkspace` once (or any task that triggers Forge setup) so
  `~/.gradle/caches/minecraft` is populated.
* **`duplicate entry: mixins.lemonclient.refmap.json`** — a stale refmap was left
  in `build/classes`. Run `gradle clean build`; the annotation processor output is
  redirected to `build/tmp/` and the shipped refmap lives in
  `src/main/resources`.
