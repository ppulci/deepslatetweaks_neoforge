# HANDOFF — Deepslate Tweaks (NeoForge)

Orientation document for future agents/developers working on this repo. Read this alongside `README.md` (player-facing description) before making changes.

## What this mod does

Lowers the hardness of Deepslate, Cobbled Deepslate, and all eight deepslate ore variants to match their Stone-world counterparts, so mining below Y=0 feels like classic pre-1.17 mining. Nothing else — no new blocks, items, config, or world data.

## Repo layout

| Path | Purpose |
|---|---|
| `src/main/java/com/syco/deepslatetweaks/DeepslateTweaks.java` | Mod entrypoint. Logs the effective hardness of deepslate/cobbled/iron-ore on load (expected 1.5/2.0/3.0 — vanilla values mean the mixin broke) plus controls stone/dirt (must stay 1.5/0.5 — anything else means the mixin over-applied); all real behavior lives in the mixin. |
| `src/main/java/com/syco/deepslatetweaks/mixin/BlocksMixin.java` | The entire implementation — 10 `@ModifyArgs` injections into `Blocks.<clinit>`. |
| `src/main/resources/deepslatetweaks.mixins.json` | Mixin config; registered via the `[[mixins]]` block in `neoforge.mods.toml` (same in dev and prod). `build.gradle` also writes a `MixinConfigs` manifest attribute — redundant on NeoForge, harmless. |
| `src/main/templates/META-INF/neoforge.mods.toml` | Mod metadata **template** — properties like `${mod_version}` are expanded by the `generateModMetadata` task in `build.gradle`. Edit the template, not any generated copy. |
| `gradle.properties` | Single source of truth for MC/NeoForge versions and mod version. (Parchment was removed at the 26.1 port — official names ship unobfuscated now.) |
| `build.gradle` | ModDevGradle 2 setup (2.0.150 since the 26.3 port — 2.0.141 failed to recompile 26.3 sources in NFRT). Output jar name: `deepslatetweaks_neoforge-<minecraft_version>` (set in the `base` block). |

## How the implementation works (and why)

All vanilla blocks are constructed in the static initializer of `net.minecraft.world.level.block.Blocks`. Each registration passes a `BlockBehaviour.Properties` builder, and hardness/resistance are set via `Properties.strength(float, float)`.

`BlocksMixin` uses `@ModifyArgs` targeting `strength(FF)` inside `<clinit>`, with a **`@Slice` per block** to pick out the right call among the hundreds in that initializer:

- `from` anchors on the `GETSTATIC` of the block's `net.minecraft.references.BlockItemIds` ResourceKey constant (e.g. `BlockItemIds.DEEPSLATE`), which begins that block's registration. (Before MC 26.2 this anchored on the registry-name string constant, e.g. `"deepslate"` — 26.2 removed those strings from `Blocks.<clinit>`.)
- `to` anchors on the `PUTSTATIC` of the block's field (e.g. `Blocks.DEEPSLATE`), which ends that block's registration.
- Opcodes are pinned on both anchors because `Blocks` fields are also *read* later in `<clinit>` (e.g. `Properties.ofLegacyCopy(DEEPSLATE)`).
- The single `strength(FF)` call between those two anchors is the one modified.

This approach was chosen over alternatives because:

- **No block replacement**: the block instances are unchanged, so registry IDs, tags, loot tables, and other mods' references are unaffected. The mod is invisible except for break speed.
- **Server-side effective**: break speed is server-authoritative, so the mod works on a server even if clients don't have it.

Values applied (vanilla → modded hardness): Deepslate 3.0 → 1.5 (Stone), Cobbled Deepslate 3.5 → 2.0 (Cobblestone), all deepslate ores 4.5 → 3.0 (surface ores). Resistance args are also set but to their existing vanilla values (6.0 for deepslate/cobbled, 3.0 for ores), so effectively unchanged.

## Known concerns / fragility

0. **Unmatched slice anchors fail SILENTLY, not loudly.** Observed on the 26.2 port: when the old string-constant `from` anchors stopped matching, the slices silently widened to the start of `<clinit>` instead of erroring — handlers clobbered unrelated blocks (stone, dirt, ...), nothing crashed, and `defaultRequire: 1` was satisfied because each handler still matched ≥1 instruction. Only the startup self-check log exposed it. This is why the self-check line includes vanilla CONTROL blocks (stone 1.5, dirt 0.5) — check it after every port, and diagnose breakage by diffing `build/moddev/artifacts/minecraft-patched-<ver>-sources.jar` across versions (plus `javap -c` on the `-merged.jar` when needed).
1. **Slice anchors are version-fragile.** The mixin depends on (a) the `BlockItemIds.<NAME>` GETSTATIC appearing at the start of each block's registration, (b) exactly one `strength(FF)` call between the anchors, and (c) the `Blocks` field descriptors staying the same. Mojang refactors to `Blocks`/`BlockBehaviour` (or a NeoForge patch) can silently break a slice. `defaultRequire: 1` in `deepslatetweaks.mixins.json` is the safety net: **if an injection fails to apply, the game crashes at startup rather than silently shipping vanilla values.** That's intentional — keep it.
2. **Per-version updates are expected work.** History shows a commit per MC version (1.21.1 → 1.21.4 → 1.21.8 → 1.21.11 → 26.1.2 → 26.2). The update procedure is: bump `minecraft_version`, `minecraft_version_range`, `neo_version` in `gradle.properties`, launch the client (`gradlew runClient` or the IDE run config), and confirm it reaches the title screen — a mixin application failure crashes immediately, which is your regression signal. Then check the "Effective hardness" line the mod logs at startup (1.5/2.0/3.0 = working). The full gated procedure (all three loaders) is the `update-deepslate-tweaks` skill in `.claude/skills/update-deepslate-tweaks/SKILL.md`.
3. **Duplicated boilerplate.** Ten nearly identical `@ModifyArgs` methods differing only in anchor strings and values. Any change to the pattern must be made ten times. Mixin annotations require compile-time constants, so this can't be trivially looped — but see improvements below for alternatives.
4. **Values are hardcoded** — no config. Users who want a different balance (e.g. deepslate slightly slower than stone but faster than vanilla) can't adjust it.

## Untouched blocks (possible scope questions)

The mod deliberately covers only the blocks players mass-mine while caving. Not covered: polished deepslate, deepslate bricks/tiles (and their stairs/slabs/walls), chiseled/cracked variants, infested deepslate, and reinforced deepslate. Crafted/decorative variants arguably *should* keep their vanilla strength; if a user requests parity there, treat it as a scope decision, not an oversight.

## Future improvement ideas

- **Config support** (NeoForge `ModConfigSpec`): toggle per block group, custom hardness values. Caveat: `Blocks.<clinit>` runs very early — likely before config load — so a config-driven approach probably needs a different mechanism than the current mixin (see next item).
- **Consider replacing the mixin with a runtime approach**: iterating `BuiltInRegistries.BLOCK` after registration and rewriting `BlockBehaviour.destroyTime` per BlockState (accessible reflectively or via accessor mixin/AT on `BlockBehaviour` and `BlockBehaviour.BlockStateBase`). This would collapse the ten injections into a data-driven loop, enable config, and be far less version-fragile. Trade-off: mutating supposedly-immutable vanilla state feels dirtier, and timing relative to other mods' queries matters.
- **Automated verification**: a NeoForge gametest (run configs already exist in `build.gradle`, `gameTestServer`) asserting `Blocks.DEEPSLATE.defaultDestroyTime() == 1.5F` etc. would turn the per-version update check into a one-command test instead of a manual in-game check.
- **Multi-version maintenance**: releases for older MC versions come from this repo's history/branches; there is also a separate (non-NeoForge) repo for other loaders per the README. Keep parity in mind when changing behavior.

## Verifying the built jar works OUTSIDE the dev environment

History lesson: a past release shipped with mixins that worked in dev but silently did nothing in
production. Never trust `runClient` alone — verify the actual `build/libs` jar in a real install
before publishing. (Last done for 2.2.0 on MC 26.3 / NeoForge 26.3.0.119: passed.)

**Why dev/prod mixin mismatches happen, and why this setup resists them:**

1. *Config registration*: On NeoForge, mixin configs are discovered from the `[[mixins]]` block in
   `META-INF/neoforge.mods.toml` — the same mechanism in dev and production, so the old-Forge
   failure mode (config registered only via dev tooling, `MixinConfigs` manifest attribute missing
   from the shipped jar) can't occur. Our `build.gradle` still writes the manifest attribute too;
   it's redundant on NeoForge but harmless. When checking a built jar, confirm: the mixin json is
   at the jar root, and the packaged mods.toml contains `[[mixins]]` with **no unexpanded
   `${...}` template placeholders** (the metadata is generated from `src/main/templates`).
2. *Refmaps*: Not needed on NeoForge — the runtime uses official names (and Minecraft is fully
   unobfuscated since 26.1). A missing refmap was the classic cause of prod-only mixin failure on
   old toolchains; it cannot happen here. Do not re-add a `refmap` entry to the mixin config.
3. *Silent failure is structurally blocked*: `"required": true` + `"defaultRequire": 1` in
   `deepslatetweaks.mixins.json` make any non-applying injection a startup crash instead of a
   no-op. Never remove these.
4. *Positive proof in every log*: the mod constructor logs
   `Effective hardness — deepslate: 1.5, cobbled: 2.0, deepslate iron ore: 3.0` at startup.
   Vanilla values (3.0/3.5/4.5) in that line = mixin not applied. This works in dev, on servers,
   and in end-users' logs.

**Production smoke-test procedure (headless, ~5 min, no manual play needed):**

1. Download `https://maven.neoforged.net/releases/net/neoforged/neoforge/<version>/neoforge-<version>-installer.jar`.
2. `java -jar installer.jar --install-server <empty dir>` (a Gradle-provisioned JDK works:
   `%USERPROFILE%\.gradle\jdks\...`).
3. Copy the built jar from `build/libs/` into `<dir>/mods/`; write `eula=true` to `<dir>/eula.txt`.
4. From `<dir>`: `java @user_jvm_args.txt @libraries/net/neoforged/neoforge/<version>/win_args.txt --nogui`
   (`unix_args.txt` on Linux/macOS).
5. Watch the log for the "Effective hardness" line with modded values AND `Done (...s)!`.
   A block-hardness mod is fully verifiable on a dedicated server because breaking speed is
   server-authoritative.

## Release notes / publishing

- Published on CurseForge (project 632466) and Modrinth (project `Jc0FvX5i`); links/badges in `README.md`.
- **Versioning convention (applies across the NeoForge/Forge/Fabric repos):** `mod_version` tracks CONTENT only and must be identical across every loader and game version shipping that content. Never bump it for a port — game version and loader are carried by the filename (`archivesName` includes `minecraft_version`) and platform metadata. Bump MINOR for new user-facing capability (e.g. 2.2.0 added the startup self-check diagnostics), PATCH for bugfixes, MAJOR for gameplay redesign; a content bump means coordinated releases in all three loader repos.
- Current version: 2.2.0 (shipped for MC 26.1.2, 26.2 and 26.3 — same content, different ports). The 26.3 build targets NeoForge **26.3.0.119 (stable)**; the 26.2 build targeted 26.2.0.11-beta. The mixin survived 26.2 → 26.3 unchanged (self-check verified in dev and on a clean production server).
- Build with `gradlew build`; jar lands in `build/libs/`.
- License is All Rights Reserved.
