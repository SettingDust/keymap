# Keymap Rewrite

![cover](images/cover_0.7.0.png)

<div style="text-align: center">
<p>Visual key remapping mod for Minecraft</p>

[![downloads](https://cf.way2muchnoise.eu/keymap.svg)](https://www.curseforge.com/minecraft/mc-mods/keymap)
[![1.18.2](https://img.shields.io/circleci/build/gh/Einjerjar/keymap/v2?label=v2&logo=circleci&style=flat-square)](https://github.com/Einjerjar/keymap/tree/v2)
[![1.17.2](https://img.shields.io/circleci/build/gh/Einjerjar/keymap/v2-1.17.1?label=v2-1.17.1&logo=circleci&style=flat-square)](https://github.com/Einjerjar/keymap/tree/v2-1.17.1)
[![1.19](https://img.shields.io/circleci/build/gh/Einjerjar/keymap/v2-1.19?label=v2-1.19&logo=circleci&style=flat-square)](https://github.com/Einjerjar/keymap/tree/v2-1.19)
</div>

## Compatibility

Install **one** keymap JAR on the client. Fabric also needs Fabric API. Mod Menu is optional.

| Minecraft | Loaders | Java |
| --- | --- | --- |
| 1.20.1 | Forge 47 or Fabric | 17 |
| 1.21 through 1.21.11 | NeoForge or Fabric | 21 |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | NeoForge or Fabric | 25 |

Build with JDK 25 and `./gradlew check releaseJar finalSourcesJar`. The installable JAR goes to `build/release/`. Use `./gradlew tasks --all` to list individual client and compile tasks.

The version table in `buildSrc/src/main/kotlin/keymap/Releases.kt` pins dependencies. Shared code lives in `common`, loader entry points in `fabric`, `forge` and `neoforge`, and API-specific implementations in `src/compat`. Each target selects one implementation per API change. Fabric loads a nested JAR for its Minecraft version. NeoForge selects a versioned package at startup and gates its Mixins by the same version.

### License

Dust's Keymap is distributed under the [Apache License 2.0](LICENSE). The original Keymap code retains its ISC license. See [NOTICE](NOTICE) for the original terms and artwork credits.

### Publishing

Set `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` in GitHub Actions secrets. Update `changelog.md` before tagging. Push a tag such as `0.11.0` (stable), `0.12.0-alpha.1` or `0.12.0-beta.1` to publish to both platforms. The tag supplies the Gradle version. Branch pushes do not publish.

The workflow uploads the same client JAR from `build/release/` to Modrinth and CurseForge. `releaseMetadata` reads supported Minecraft versions from the build matrix. Fabric requires Fabric API. Forge is for 1.20.1 only and NeoForge is for the newer listed versions.

If only one upload succeeds, verify the files on both sites. Run **Publish Keymap** manually with the original tag and the missing platform.

## TOC

* [Overview](#overview)
    * [Important Stuff](#important-stuff)
    * [Colors](#colors)
    * [Queries](#queries)
    * [Screenshots](#screenshots)
    * [Support](#support)

## Overview

### Important stuff

- Press the `Grave Accent` / `Backtick` ``( ` )``, or the key under the Escape key to show the mapper while playing
- `CTRL+F` : focus search box
- Register all other mouse keys using the `Other Mouse` button by clicking directly on it
- You can use `CTRL`, `SHIFT` and `ALT` as keybind modifiers
- The modifier system does not block the default use of the modifier keys, that is to say;
    - Pressing `CTRL+Q` while walking, will make you sprint
    - Pressing `SHIFT+W` will make you crouch ,but will not make you walk
- You can still assign modifier keys by themselves normally
- You cannot bind multiple keymaps to a single combination

### Keyboard and mouse icons

Keymap includes a GUI atlas adapted from [Kenney Input Prompts Pixel](https://kenney.nl/assets/input-prompts-pixel) (CC0 1.0), with additional keycaps in the same style.

Resource packs can replace `assets/keymap/textures/gui/input_prompts.png` alone if they keep the layout and aspect ratio. A 512×512 PNG can use the original 256×256 logical coordinates. To rearrange icons, also replace `assets/keymap/input_prompts.json`. The highest priority index replaces the entire mapping.

```json
{
  "atlas_width": 256,
  "atlas_height": 256,
  "keys": { "key.keyboard.1": [0, 0, 16, 16] }
}
```

Each Minecraft input name maps to `[x, y, width, height]` in logical pixels from the top left. Reload with F3+T. Missing or invalid regions and printable keys with different layout labels use text. Set `keys` to `{}` for a text-only keyboard.

### Colors

|              Color | Legend            |
|-------------------:|-------------------|
|            `white` | Not Assigned      |
|            `green` | Assigned          |
|           `yellow` | Selected          |
|              `red` | Conflict          |
| `small yellow box` | Modifier assigned |

### Queries

|          Format | Effect           |
|----------------:|------------------|
| `(sample text)` | Category         |
|  `@sample_text` | Category (slug)  |
| `{sample text}` | Mod name         |
|  `#sample_text` | Mod name (slug)  |
| `{sample text}` | Bound key        |
|  `$sample_text` | Bound key (slug) |

### Screenshots

![ss1](images/2022-06-24_00.40.47.png)

![ss2](images/img_debug.png)

![ss3](images/img_settings.png)

## Support

<a href='https://ko-fi.com/X8X831J1L' target='_blank'><img height='36' style='border:0px;height:36px;' src='https://cdn.ko-fi.com/cdn/kofi1.png?v=2' border='0' alt='Buy Me a Coffee at ko-fi.com' /></a>