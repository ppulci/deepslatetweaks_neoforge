---
name: update-deepslate-tweaks
description: Port the Deepslate Tweaks Minecraft mod (NeoForge, Forge, or Fabric repo) to a new Minecraft / loader version, verify the mixin still applies correctly in dev AND in a production server install, and build the release jar. Use when asked to update, port, or bump any deepslatetweaks_* repo to a new game or loader version.
---

# Update Deepslate Tweaks to a requested version

Deepslate Tweaks lives in three sibling repos under `C:\Users\Peter\Idea Projects\`:
`deepslatetweaks_neoforge`, `deepslatetweaks_forge`, `deepslatetweaks_fabric`. All three ship a
byte-identical `mixin/BlocksMixin.java` (10 `@ModifyArgs` on `Properties.strength(FF)` inside
`Blocks.<clinit>`, one `@Slice` per block) and the same startup self-check log line. Loader
differences are in the table at the bottom.

Follow the steps in order. Each one gates the next, so don't skip or reorder them.

## Step 0: Baseline and orient

1. Read the repo's `HANDOFF.md` (orientation, fragile points, and the per-loader smoke-test
   procedure) and `README.md`.
2. Make sure a JDK 25 can start Gradle (`java -version` or `JAVA_HOME`). Gradle provisions the
   *toolchain* JDK itself, but `gradlew` needs a JVM to bootstrap. A fresh machine may have
   none (and no `~/.gradle`). In that case, ask the user to install Temurin 25.
3. Run `gradlew build` on the untouched repo. If it's already red, stop and report. You can't
   diagnose a version-bump failure on top of a broken build.
4. Read the surface: `gradle.properties`, `build.gradle`, `settings.gradle`, the gradle wrapper
   properties, `BlocksMixin.java`, `deepslatetweaks.mixins.json`, and the mod metadata (a
   template on NeoForge).

## Step 1: Bump to the requested version

Look up version numbers from authoritative sources. Don't trust training data: the versioning
scheme itself changed (1.21.x became calver 26.x in 2026).

- NeoForge: `https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml`.
  Breaking changes are explained at `neoforged.net/news/`. The projects.neoforged.net page is
  rendered with JS, so fetching it is useless.
- Forge: `https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml` /
  files.minecraftforge.net. Forge may lag or skip versions, so check a target exists before you
  promise it.
- Fabric: `meta.fabricmc.net` (loader, installer) and `fabricmc.net/develop` (Fabric API and
  Loom).
- Prefer stable over beta. If only a beta exists, use it and record that in HANDOFF.md
  ("re-verify when stable drops").
- Check the Gradle plugin version (ModDevGradle, ForgeGradle, Loom) on its portal or maven.
  Don't assume it needs a bump.
- Edit `gradle.properties`: game version, version range, loader/API versions.
- **Don't touch `mod_version` for a port.** It tracks content only and must stay identical
  across all three repos. Only bump it for a content change, and then release from all three
  repos together.

## Step 2: Compatibility changes

Read the loader's release notes for the target version and apply the toolchain and code changes
they call for. Reference facts:
- Since MC 26.1: Java 25 (`java.toolchain.languageVersion`, plus `compatibilityLevel` in the
  mixin json where present), Gradle 9.1+, game unobfuscated (Parchment/yarn/refmaps are obsolete).
- To check whether an uncertain enum or API exists, pull the class out of the resolved
  dependency jar in the Gradle cache and grep it, or run `javap` on it. A JDK lives under
  `~/.gradle/jdks`.
- Fold cheap housekeeping (dead code, unused imports) into the port.
- If the build fails **before our code compiles**, in a toolchain task such as NeoForge's
  `createMinecraftArtifacts` (NFRT "Node action for recompile failed" with errors inside
  `net.minecraft.*`), the Gradle plugin is too old for the new game version. Bump it to the
  latest version (26.3 needed ModDevGradle 2.0.141 → 2.0.150).
- Don't edit build files with Windows PowerShell `Set-Content -Encoding utf8`. It writes a BOM,
  and Gradle then fails with `Unexpected character` at line 1. Use the Edit tool or `sed`.
- Treat versions on unverified branches (e.g. ones prepared by a cloud session without network
  access) as guesses. Re-check them against the maven metadata.

## Step 3: Compile

`gradlew build` must pass. **A passing compile proves nothing about the mixin targets.** Only a
runtime launch tests those.

## Step 4: Runtime check in dev (the self-check line is the test)

Run `gradlew runClient` in the background and grep the log for both success and failure signals:
`Effective hardness|Critical injection|InjectionError|crash report|FAILURE:|Sound engine started`.
Kill the client (by its task id) once you have the line.

Expected: **deepslate 1.5, cobbled 2.0, deepslate iron ore 3.0; controls stone 1.5, dirt 0.5.**
- Vanilla values (3.0 / 3.5 / 4.5) mean an injection didn't apply.
- Wrong control values, or a tweaked block showing another handler's value, mean a **slice
  widened**. See the gotcha below.

Read this value-level check every time. "Reached the title screen with no mixin errors" is
**not** proof. That exact state shipped a silent breakage in the 26.2 port.

Also grep for `Mods loaded with N warning(s)`. Any load warning about our mod makes NeoForge
show a full-screen warning list before the title screen, which users report as a "crash". Fix
these before release. For example, 26.3 deprecated `logoFile` in `neoforge.mods.toml`, so use
`iconFile` for the square `icon.png`.

Benign noise, don't chase it: the mixin DEBUG line `Compatibility level JAVA_25 ... higher than
the maximum level supported by this version of mixin`.

### Gotcha: unmatched slice anchors fail silently
If a `@Slice` `from` anchor matches nothing, mixin doesn't error. The slice silently widens to
the start of `<clinit>`. Every handler then rewrites every `strength(FF)` from the top of the
method down to its own block, and the last handler applied wins. `defaultRequire: 1` is still
satisfied, so nothing crashes. In 26.2, Mojang removed the registry-name strings (`ldc
"deepslate"`) the old anchors used, and that is exactly how it broke.

Current anchors: `from` = `@At(FIELD, opcode=GETSTATIC)` on
`Lnet/minecraft/references/BlockItemIds;<NAME>:Lnet/minecraft/references/BlockItemId;`, and
`to` = `@At(FIELD, opcode=PUTSTATIC)` on `Blocks.<NAME>`. Keep the opcodes pinned, because
`Blocks` fields are also *read* later in `<clinit>` (`Properties.ofLegacyCopy(DEEPSLATE)`).

### Diagnosing a broken slice
1. Diff the decompiled `Blocks` between the old and new versions. On NeoForge, MDG keeps
   `build/moddev/artifacts/minecraft-patched-<ver>-sources.jar` for every version built (Forge
   and Fabric caches have equivalents).
2. For ambiguous cases, run `javap -c` on `Blocks.class` from the `-merged.jar` and grep for the
   anchors the mixin relies on.
3. The handler values are distinctive (1.5/2.0/3.0), so the observed values show which handler
   clobbered which block.
4. After fixing it in one repo, **copy the same `BlocksMixin.java` to the other two repos**. It
   must stay identical across them for the same MC version.

## Step 5: Build the jar

Run a final `gradlew build`. The jar lands in `build/libs/` with a name stamped with the
version.

## Step 6: Verify the shipped jar (required, because dev runs don't use the jar)

A past release worked in dev and shipped with mixins that weren't wired up. Both sub-steps are
mandatory.

**6a. Static inspection.** Open the jar as a zip and confirm:
- `deepslatetweaks.mixins.json` is at the root;
- the metadata file registers it (see the table) and contains **no unexpanded `${...}`**;
- on Forge, `META-INF/MANIFEST.MF` has `MixinConfigs: deepslatetweaks.mixins.json`;
- the classes and assets are present.

**6b. Headless production server smoke test** (~5 min). Use the loader's official installer to
install a server into an empty scratch dir. Copy the jar into `mods/`, write `eula=true`, launch
with `--nogui`, and grep for the self-check line with the **modded** values **and** `Done (...s)!`.
Block hardness is server-authoritative, so a dedicated server fully verifies the mod. Benign on
first boot: `Failed to load properties from file: server.properties`. Also benign on Windows:
`Appender DebugFile` errors citing `io.netty.channel.kqueue.Native` / `epoll.Native` (Netty probing
non-Windows transports; seen on Forge 26.3). The exact commands per
loader are in the table below and in each repo's HANDOFF.md.

## Wrap-up
- Update HANDOFF.md: the shipped versions, any beta caveat, and any new fragility you learned
  about. Fold lessons that apply to all loaders back into this skill.
- Commit with a message like `Updated to <mc> (<Loader> <ver>)`. Commit or push only when the
  user asks.
- If the port needed code changes, make sure all three repos got them.

## Loader divergence table

| Aspect | NeoForge | Forge | Fabric |
|---|---|---|---|
| Version props | `minecraft_version`, `minecraft_version_range`, `neo_version` | `minecraft_version`, `minecraft_version_range`, `forge_version`, `forge_version_range`, `loader_version_range` | `minecraft_version`, `loader_version`, `loom_version`, `fabric_api_version` |
| Gradle plugin | ModDevGradle (`net.neoforged.moddev`) | ForgeGradle 7 | Fabric Loom (`net.fabricmc.fabric-loom` since 26.x) |
| Metadata | `src/main/templates/META-INF/neoforge.mods.toml` (template, expanded by `generateModMetadata`) | `src/main/resources/META-INF/mods.toml` (expanded by `processResources`) | `fabric.mod.json` (`${version}` expanded by `processResources`) |
| Mixin config registration | `[[mixins]]` in mods.toml, same in dev and prod | **Prod:** `MixinConfigs` manifest attribute (load-bearing, a missing one is a silent prod failure). **Dev:** `--mixin.config` run arg | `"mixins"` array in fabric.mod.json, same in dev and prod |
| Refmap (26.x) | None, never add one | None | None, since intermediary is a stub on unobfuscated 26.x. Never re-add one (it was required on ≤1.21.x) |
| Server install (6b) | `java -jar neoforge-<v>-installer.jar --install-server <dir>`, then `java @user_jvm_args.txt @libraries/net/neoforged/neoforge/<v>/win_args.txt --nogui` | `java -jar forge-<mc>-<v>-installer.jar --installServer <dir>`, then launch with the generated `run.bat`/`run.sh` (add `--nogui`) | `java -jar fabric-installer.jar server -dir <dir> -mcversion <mc> -loader <v> -downloadMinecraft`, then `java -jar fabric-server-launch.jar --nogui`. **Also drop a matching Fabric API jar into `mods/`** (hard dependency) |
| Pace | Tracks MC quickly, often beta first | May lag or skip | Tracks MC quickly |

## History (for context)
- 1.21.11 → 26.1.2: only config changes (Java 25, Parchment/yarn removed). The mixin survived.
- 26.1.2 → 26.2: the mixin broke **silently** (see the gotcha). The self-check caught it and the
  anchors were moved to `BlockItemIds`/`Blocks` with pinned opcodes. Stone and dirt controls were
  added to the self-check.
- 26.2 → 26.3 (NeoForge 26.3.0.119, stable): the mixin survived unchanged. The only change
  needed was ModDevGradle 2.0.141 → 2.0.150, because NFRT couldn't recompile 26.3 sources.
