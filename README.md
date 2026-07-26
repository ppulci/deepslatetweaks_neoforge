# Deepslate Tweaks *(neoforge repo)*

This mod lowers the strength value of Deepslate and Cobbled Deepslate to that of Stone. This change makes the time it takes to mine Deepslate and Stone equivalent, speeding up the players exploration. It encourages players to venture deeper into the world and removes the punishing feeling of doing so.

![Demo](https://media3.giphy.com/media/v1.Y2lkPTc5MGI3NjExOGducWYzaDN3bjhyMzZtd2U3MWhiNjZsb3Vrb2tubnYxMGJ5ZnV0bSZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/eCp73D7FMXpjzPaPCF/giphy.gif)


This is the repo for the Neoforge version of Deepslate Tweaks. This version of the code is only valid for the Neoforge platform.

## Configuration

Every block the mod changes is configurable. Launch the game once and the mod writes `config/deepslatetweaks.toml`, then edit any value and **restart** — block properties are built during startup, so changes cannot apply to a running game.

```toml
[deepslate]
	hardness = 1.5
	blast_resistance = 6.0
```

- `hardness` — how long the block takes to mine. Lower is faster.
- `blast_resistance` — resistance to explosions. Unrelated to mining.

All ten blocks are listed separately: Deepslate, Cobbled Deepslate, and the eight Deepslate ores. Defaults match the mod's original behaviour, so an existing world plays exactly as before. The generated file includes vanilla reference values and suggested ranges. Values outside the allowed range are clamped rather than rejected, and a malformed file falls back to defaults instead of crashing the game.

## Multiplayer

**Every player on the server needs this mod.** Clients without it are refused at login with a message naming Deepslate Tweaks. This is deliberate: block hardness is applied independently on each side, so a client without the mod would silently mine at vanilla speed with no indication anything was wrong.

Players should also use the **same config as the server**. On join, the server sends its values and any differences are reported in chat and in the client log. Mismatches are reported, not corrected — a client whose hardness is lower than the server's may see blocks appear to break and then reappear. The simplest approach is to distribute the config file alongside the jar and treat it as a server-wide setting.

**Available on CurseForge or Modrinth! Download By Clicking Below!**

[![CurseForge Downloads](https://cf.way2muchnoise.eu/full_632466_downloads.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/deepslate-tweaks)
[![Downloads](https://img.shields.io/modrinth/dt/Jc0FvX5i?logo=modrinth&style=for-the-badge&logoColor=4c1&labelColor=2D2D2D)](https://modrinth.com/project/Jc0FvX5i)