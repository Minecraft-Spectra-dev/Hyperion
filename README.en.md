# Hyperion

> [!note]
>
> Last Modified in [`65858c5`](https://github.com/Minecraft-Spectra-dev/Hyperion/commit/65858c527a5d6f7fe3026573670fd9ae65d84e50)

![Hyperion · Minecraft interface customization mod](docs/Hyperion-06-Landscape.png)

[![Hyperion 0.2.0-beta.5](https://img.shields.io/badge/Hyperion-0.2.0--beta.5-4576D8?style=flat&labelColor=273346)](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/tag/v0.2.0-beta.5)
![Minecraft 26.3 and 26.4.x](https://img.shields.io/badge/Minecraft-26.3%20%7C%2026.4.x-36865D?style=flat&labelColor=273346)
![Fabric](https://img.shields.io/badge/Loader-Fabric-B49259?style=flat&labelColor=273346)
[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-7662B5?style=flat&labelColor=273346)](LICENSE)

[简体中文](README.md)

**QQ group (Chinese)** 1077956280 · [Releases](https://github.com/Minecraft-Spectra-dev/Hyperion/releases) · [Report an issue](https://github.com/Minecraft-Spectra-dev/Hyperion/issues)

Hyperion is a client-side Fabric mod. Press **F8**, or choose **Options** on the title screen or in the pause menu, to open its panel and adjust the HUD layout, text, main menu and game assists. Your key bindings and favorites are kept when you update.

> [!NOTE]
> The detailed documentation linked from this page is currently available in Chinese only.

## Quick start

You need Java 25, Fabric Loader 0.19.5 or later, and the Fabric API build for your version of Minecraft. Close the game, put the **one JAR** that matches your version in the `mods` folder of your client instance, and disable any older version of Hyperion. Nothing needs to be installed on the server.

| Minecraft | Download | Fabric API version for reference |
| --- | --- | --- |
| 26.4.x | [Hyperion beta.5 · mc26.4](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.5/hyperion-0.2.0-beta.5%2Bmc26.4.jar) | 0.169.4 for 26.4, 0.170.1 for 26.4.1 |
| 26.3 | [Hyperion beta.5 · mc26.3](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.5/hyperion-0.2.0-beta.5%2Bmc26.3.jar) | 0.166.2 |

## New in beta.5

| Feature | Where to find it | What it does |
| --- | --- | --- |
| [VoxLumen sidebar](hyperion/README.md#voxlumen-侧栏) · 26.4.x only | Mods → VoxLumen ray tracing | Manage libraries, import or export settings, and adjust colors with gradient sliders at the side of the screen |
| [HUD and Jade appearance](hyperion/README.md#常驻信息框与-jade) | HUD → Style | Adjust the background color, corner radius, border, opacity and shadow. Jade can match the HUD or be styled separately |
| [Extended FPS](hyperion/README.md#设置速查) | HUD → Basics | See the average frame rate, 1% low and 0.1% low of the last 60 seconds below the FPS counter |
| [Title screen music](hyperion/README.md#标题屏幕背景音乐) | Interface → Layout | Choose in-game tracks or drop in local music, and set the interval between tracks |
| [Screenshot privacy](hyperion/README.md#提醒与隐私) | HUD → Basics | Turn on both **Privacy mode** and **Only in screenshots** to keep seeing the HUD during normal play |

### FFmpeg is recommended

> [!IMPORTANT]
> **Video backgrounds for the main menu** and **title screen music** in formats such as MP3, M4A, FLAC, WAV and MP4 require [FFmpeg](https://ffmpeg.org/download.html), which you need to install on your system separately. Hyperion does not download FFmpeg automatically.
>
> Image backgrounds and OGG Vorbis music work without FFmpeg. Tracks that cannot be played are grayed out and skipped automatically.

On Windows, you can install it with the following command. **Restart your launcher** afterwards.

```powershell
winget install --id Gyan.FFmpeg.Essentials -e
```

If `ffmpeg -version` prints a version number, the installation was successful. For a portable copy or a custom location, see [Setting the FFmpeg path](hyperion/README.md#ffmpeg).

## Features by page

| Page | Features |
| --- | --- |
| Favorites | Favorite settings, search options, and edit shortcuts and the quick wheel |
| HUD | Frame rate, status effects, durability alerts, world clock, HUD layout and privacy mode |
| Game assists | 0–1500% gamma, camera steadying, health and air alerts, portal coordinate conversion, tool protection at low durability, drop confirmation and inventory counts |
| Interface | Fonts, tooltips, liquid glass, backgrounds, main menu, title screen music and map styles |
| Music | Playback status, cover art, synced lyrics, progress and lyrics offset |

**VoxLumen** must be installed separately. Its sidebar is docked on the left by default; use the dock button in the title bar to move it to the right. Hold **P** to view the scene, and press **Esc** to cancel the preview. Importing only updates the draft, and nothing is saved until you choose **Apply**. The default preset folder is `config/voxlumen/presets/`. The library, import and export buttons require a version of VoxLumen that provides the corresponding interfaces.

Optional integrations also include Xaero’s Minimap, Xaero’s World Map, JEI, Jade and Super Resolution. Install the ones you want separately. Hyperion does not bundle other mods or modify their JARs.

[Full settings and compatibility guide (Chinese)](hyperion/README.md)

## Building from source

Use PowerShell 7 and JDK 25 on Windows. The build script reads the game, Loader and Fabric API from a Fabric instance that has been launched at least once, and selects the source code for that instance’s version. Instances are located in `.minecraft/versions/`, and dependencies in `.minecraft/libraries/`. Both merged PCL instances and instances that inherit from vanilla are supported; the latter need the corresponding vanilla folder to be kept.

Open PowerShell in the root of the repository. Replace the example paths below with your own. You can skip the second line if `JAVA_HOME` is already set.

```powershell
$env:HYPERION_INSTANCE = 'D:\Games\.minecraft\versions\26.3-Fabric-0.20.1'
$env:JAVA_HOME = 'D:\Java\jdk-25'
./hyperion/build.ps1
```

The built mod is placed in `hyperion/build/`. You can also pass `-Instance` and `-Jdk` directly to the build script. For test builds, `-Version` sets the version number used in both the file name and the mod metadata. The build checks the keys and placeholders of all five language files.

## Privacy

Hyperion stores its preferences locally in `config/hyperion.properties`. Online lyrics are off by default. When they are on and neither the player nor your local files have matching lyrics, Hyperion sends the song title and artist to LRCLIB. The track length is only used for matching on your computer. These requests are disabled while privacy mode hides information at all times. **Only in screenshots** does not disable online matching. See [Network and privacy](hyperion/README.md#网络与隐私) for details.

## License

Hyperion’s own code is licensed under the [GNU Lesser General Public License v3.0](LICENSE) (SPDX identifier `LGPL-3.0-only`). The [full text of the GNU GPL v3](hyperion/src/main/resources/META-INF/licenses/modern-text-engine/GPL-3.0.txt) is also available. Third-party components remain under their own licenses.

- [Modern UI and Modern Text Engine: origin, changes and LGPL license](hyperion/src/main/resources/META-INF/licenses/modern-text-engine/NOTICE.txt)
- [OFL license for the Hyperion Sans font subset](hyperion/src/main/resources/assets/hyperion/ui/OFL.txt)
- [Lucide icon license](hyperion/src/main/resources/assets/hyperion/ui/LICENCE-Lucide.txt)

This is an independent client-side mod. It is not affiliated with the projects above or with Minecraft.
