# Hyperion 0.2.0-beta.5

> [!note]
>
> Last Modified in [`d9f2f33`](https://github.com/Minecraft-Spectra-dev/Hyperion/commit/d9f2f33f1ae1a5a341e9981e3523c20095622141)

[简体中文](README.md)

This version adds frame editors for the HUD and Jade. On 26.4.x, you can also manage libraries, import and export presets and adjust colors in the VoxLumen sidebar. When you upgrade, your existing preferences, favorites and key bindings carry over.

Hyperion supports Minecraft 26.3 and 26.4.x, and uses Java 25, Fabric Loader and the Fabric API for your game version. Install it on the client only. In game, press the bound panel key to open **Favorites**, or choose **Options** on the title screen or in the pause menu to enter Hyperion. On a first installation the panel key is F8. Existing instances keep their own binding. The two game versions use different JARs; see the [download table](../README.en.md#quick-start).

## Start here after updating

| Feature | Where to find it | How to use it |
| --- | --- | --- |
| [VoxLumen (26.4.x)](#voxlumen-sidebar) | Mods → VoxLumen ray tracing | Manage libraries and import or export settings in the sidebar, hold P to view the scene, and click **Apply** to save |
| Text engine | Interface → Text → Typography | Turn on **Modern text** and **In-game text**, and check for Modern Text Engine in the preview area |
| Local fonts | Interface → Text → Typography → Local fonts | Search system fonts or choose a TTF, OTF or TTC file, preview it, then click **Use font** and **Done** |
| Tooltips | Interface → Text → Tooltips → Spacing & flow | Border width from 0.25 to 4 px; 0 hides it. With the animation on, the color band travels along the whole outline |
| HUD boxes | HUD → Style → HUD frame style | Adjust the background color, text, corner radius, border and shadow, and switch between day and night preview scenes |
| Jade | HUD → Style → Jade frame style | Choose **Native**, **Match HUD** or **Custom** |
| Online lyrics | Music → Synced lyrics, Online lyrics | Public test builds have online lookup off by default. Once it is on, you do not need to import an LRC file by hand for each song |

## Language

Click **Options**, open **Language** on the **Game** page, and choose 简体中文, English (US), English (UK), Français (France) or Русский. Hyperion switches with it after the resources reload. Languages without a translation use Minecraft’s English fallback.

| Resource | Language | Favorites page title |
| --- | --- | --- |
| zh_cn | Simplified Chinese | 我的收藏 |
| en_us | American English | Favorites |
| en_gb | British English | Favourites |
| fr_fr | French | Favoris |
| ru_ru | Russian | Избранное |

The five language resources cover settings, game assists, local fonts, search, the quick wheel, the key binding list, the HUD, the main menu editor and messages. The Chinese resource also adds a Chinese translation for Xaero and key binding names for some compatible mods. Third-party mods’ own screens use their own language resources. Song titles, lyrics, file names and user input stay as they are.

Search supports the current language, English names, the original Chinese names and config keys. In French, accents can be left out; for example, typing `defilement` finds `Défilement fluide`. Searching for a detailed option in the main panel lists the matching settings page, and clicking it takes you to the match. The language files are in `assets/hyperion/lang`, and resource packs can override them key by key. The build checks the keys and placeholders of all five language files.

## Layout and appearance

New installations use the classic dark panel and the Ocean accent color by default. Transparency and background dimming are both 0%, and the dimming of a custom main menu background is 50%. Switch to Bedrock style in **Interface → Layout**; turning it off restores the previous panel material and accent color. Adjust the GUI scale in the vanilla video settings; resetting the Hyperion layout does not change that value. Smooth scrolling applies to vanilla lists and to mod lists that still use AbstractScrollArea. Dragging the scrollbar or moving with the keyboard interrupts the animation. Turning off animations also disables smooth scrolling. Custom-drawn lists need separate support from the mod concerned. It has not been separately verified with OptiFine or Sodium.

**Edit main menu** lets you drag, scale and hide main menu widgets. The HUD editor and the main menu editor use separate layouts.

### Image and video backgrounds

1. Go to **Interface → Layout → Edit main menu**. You can also open the editor from the top right of the custom main menu.
2. Click **+** on the bottom bar to choose a local file, or drag a file straight into the game window. PNG, JPG and JPEG images and MP4, M4V, WebM, MOV, MKV and AVI videos are supported. Which codecs work depends on the FFmpeg on your computer.
3. Click **Image** or **Video** to cycle through imported media of the same kind, and click **Dim** to adjust the overlay. Press Ctrl+Z to undo, or Esc to discard this layout change. Click **Panorama** to clear the background selection.
4. When the preview looks right, click **Save**. Saving enables the custom main menu, and the title screen, Options, Multiplayer and menus that use the vanilla panorama share the background. Third-party screens that draw their own background may be exceptions. Turning off **Custom menu** restores the vanilla layout and background.

Videos loop silently and continuously across menus, are cropped to fill while centered and keeping their aspect ratio, and are decoded at up to 1920 × 1080 and 30 frames per second. They stop automatically when you enter a world, and are previewed in a world only when you open the main menu editor yourself. Importing creates a copy in the instance’s `config/hyperion/backgrounds`; images are converted to PNG and videos keep their original encoding. Canceling the layout edit keeps imported media. To clean up, remove unused copies after quitting the game.

Videos **require a separately installed [FFmpeg](#ffmpeg)**. If a file is broken or the decoder is missing, the editor shows a message, and you can carry on with an image or the vanilla panorama.

### Title screen music

Under **Interface → Layout → Title screen music**, you can turn each title screen track on or off. The list is read from the tracks currently registered in the game, including those added by resource packs and other mods. You can also add or drag in audio and video files such as MP3, M4A, AAC, FLAC, WAV, OGG, Opus, WMA, MP4, MKV and WebM. For videos, only the first audio track is played. Files are copied unchanged to `config/hyperion/title_music`, without transcoding. OGG Vorbis is played directly by the game; other formats **require [FFmpeg](#ffmpeg)** to decode them in real time. You can still add them without FFmpeg; unsupported tracks are struck through, grayed out and skipped during playback. Clicking the trash can on the left twice deletes this copy and does not affect the original file. When everything is turned off, the title screen stays silent.

The interval between two tracks is set with **Title music interval** on the vanilla **Music & Sounds** page. The range is 0–60 seconds, and dragging to the far right gives **Random**, which is the vanilla random interval of 1–30 seconds. It is not affected by Music Frequency, and it also applies when only one track is on. The setting is stored in `titleMusicDelay` in `options.txt`, in seconds; blank means random. There is no 60-second limit when you enter it by hand. Edit it after quitting the game.

### FFmpeg

Video backgrounds and title screen music other than OGG Vorbis need FFmpeg. It is a separate program, and the mod does not download it. For installation, see [Quick start](../README.en.md#ffmpeg-is-recommended).

Hyperion searches in the following order. A path must point to the executable itself:

1. The JVM argument `-Dhyperion.ffmpeg=<absolute path>`
2. The environment variable `HYPERION_FFMPEG`
3. The directories in the PATH environment variable
4. The imageio-ffmpeg bundled with a user-level Python on Windows

If either of the first two is set, the later locations are not searched, and a wrong path is treated as having no FFmpeg. Restart your launcher after changing environment variables.

## Global modern text

This version includes **Modern Text Engine**, adapted for Minecraft 26.3 and 26.4.x. It is ported from ModernUI-MC commit `4724428a0be612accbc596025e2620ab3e6522fb` and uses the layout-related source code of ModernUI Core 3.13.0. You do not need to install Modern UI. Hyperion handles the game interfaces, the FreeType glyph atlas and draw submission. Modern UI’s other screens and the upstream GPU renderer are not bundled.

Text layouts are cached per thread, with capacity limited by character count and entry count. Fixed-width digits reuse layouts when the built-in font is available, keeping each digit’s actual glyph and style. User-imported fonts are always laid out with their original spacing. The HUD and the panel upload only the areas of the atlas that have changed; larger changes can switch back to uploading the whole page. When you switch fonts or layout options, or reload language resources, the related caches are updated.

Licenses, upstream locations and notes on the changes are in `META-INF/licenses/modern-text-engine/` inside the JAR. Both “Source code (zip)” and “Source code (tar.gz)” on [this version’s release page](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/tag/v0.2.0-beta.5) contain the complete adapted source code and rebuild scripts; downloading either one is enough. The ported library keeps its LGPL-3.0-or-later license. When distributing, please provide the matching source package and license notices with it.

**Interface → Text** provides three switches and two advanced settings pages. The **Modern text** preference in existing configs still takes effect. The old “vanilla menu text” favorite now points to **In-game text**.

| Setting | Effect |
| --- | --- |
| Modern text | Controls the font engine. When off, the game goes back to the original font, and the Hyperion panel uses built-in static glyphs |
| In-game text | Applies modern glyphs to the game’s common font interface. When only this is off, Hyperion’s own panel and HUD widgets still use the modern font |
| Text shadow | Controls the shadow of common glyphs and item durability digits |

It covers menus, chat, command input and completion, item tooltips, the HUD, world text and mod text drawn through the same interface. Width measurement, line wrapping and drawing share the same glyph data. Chat colors, shadows, underlines, selections, click events and bidirectional text order are supported. Existing chat is laid out again when you switch.

### Local fonts

1. Open **Interface → Text → Typography** and click the **Typeface** row or **Local fonts** at the bottom right. Press Ctrl+F or / to search by typeface name and file name. The list is divided into All fonts, System fonts, Custom fonts and Recent.
2. Click a font to see a preview. You can also click **Choose file**, press Ctrl+O or drag a file into the window. TTF, OTF and TTC are supported, up to 128 MiB per file; a TTC uses the first font in the collection. **Fonts folder** opens the instance’s `config/hyperion/fonts`; after putting fonts there, press F5 to refresh the list.
3. Click **Use font** to return to the Typography page, adjust the base size, baseline offset, FreeType hinting, mipmaps and pixel alignment, then click **Done** to save. Pressing Esc inside the picker restores the font you had before opening it. Canceling on the Typography page discards all changes made this time. To restore the built-in font, choose **Built-in** at the top of **All fonts** and save.

Files stay where they are. The settings record only the local path and up to 12 recently used fonts. If a file is missing or cannot be read at startup, Hyperion falls back to the built-in font, and the Typography page shows a message. As long as you have not saved the font settings again, putting the file back at its original path and restarting restores it. Before sharing your config, check the personal paths in `font.file` and `font.recent.*`.

To use the selected font throughout the game, turn on **Modern text** and **In-game text**, and turn off the vanilla bitmap font mode. The picker’s sample can still be previewed when global replacement is off.

### Layout and rendering

On Windows, the local Segoe UI Emoji is preferred for drawing color emoji, and system fonts such as Nirmala and Leelawadee UI supplement complex scripts. HarfBuzz handles shaping for some complex scripts and combined emoji. Advanced rendering relies on the FreeType library that ships with the game. The GUI chooses glyphs of up to 96 pixels according to the drawing matrix, while world text uses fixed sampling. The distance field option uses FreeType to generate SDFs, computes coverage before upload, and uses mipmaps and linear filtering when scaled down. It does not add full-screen post-processing to the world renderer. The text direction option controls both the bidirectional layout of paragraphs and tooltip alignment. Game language, left to right, right to left and first strong character are all available.

**Tooltips** lets you preview the corner radius, shadow, divider, centered title, gradient colors and colors taken from the name. When matching name and rarity is on, a colored item name overrides the border colors. Content that is too tall scrolls back and forth automatically, and text that is too long wraps at word and grapheme boundaries.

Under **Interface → Text → Tooltips → Spacing & flow**, adjust the horizontal padding (2 to 20), vertical padding (2 to 18) and screen margin (0 to 32), in GUI pixels. **Border width** goes from 0 to 4 px in steps of 0.25 px, with a default of 1.5 px. A width of 0 hides the border, and thick borders keep a gap of at least 1 px from the text. The live preview on the right can be used to adjust the width, colors and speed. Click Done to save; Cancel restores all the values you had on entering.

**Animated border gradient** is on by default. The loop duration ranges from 2 to 16 seconds, and new configs default to 10 seconds. This switch is independent of **Animations**. When on, a highlight circles continuously along the straight edges and rounded corners; when off, a static top-to-bottom gradient remains. To use two colors of your own, first turn off taking colors from the name and rarity, then choose the colors for both ends on the Colors page. Tooltips partially clipped by other mods use a static border.

Missing characters are tried in system fonts first, then handed to the game. Special fonts specified by resource packs, enchanting table text, private use area icons and the obfuscation effect keep vanilla handling. Text drawn by standalone renderers and text inside textures does not pass through the game’s font interface. If a custom resource pack replaces the default font, you can turn off **In-game text** on its own to restore its look.

## Durability digits

Turn on **Durability digits** and **Unbreaking multiplier** under **Survival → Gear & HP**. The number appears above the durability bar in the inventory and hotbar and is hidden at full durability. It is bold with no background, and at low durability it changes color according to the alert threshold. Items with a stack count or a special count label, and unbreakable items, get no number.

`123×2` on an ordinary tool means the actual remaining durability is 123, and with Unbreaking I it can take about 246 single-point losses on average. The tool multipliers for Unbreaking I to III are ×2, ×3 and ×4. Under the vanilla 26.3 armor rules, the armor multipliers are about ×1.25, ×1.36 and ×1.43. The multiplier is a probability estimate and does not account for Mending or actions that consume several points of durability at once. Loss rules customized by mods and data packs may differ. Turning off **Unbreaking multiplier** shows only the raw remaining value.

## Key bindings

Click **Key binds** in the sidebar, or go in through **Game → Key binds**. The list is grouped into Hyperion, vanilla categories and other mods, with the action name on the left and the current key and a per-item reset on the right. The first screen fully shows the 11 entries of the Hyperion and movement groups. Scroll down or drag the slider on the right to browse the other actions. The total number of key bindings depends on the mods currently loaded.

| Input | Effect |
| --- | --- |
| Ctrl+F or / | Focus the search box. You can type “Jump”, “World Map”, “Mouse 4”, Space, Xaero, JEI Ctrl+F and so on; separate multiple words with spaces |
| All, Conflicts, Unbound | Filter the search results further. Conflicts marks actions that duplicate a custom binding, and tells D and F3+D apart |
| Click an action row | Wait for keyboard or mouse input. Hold Ctrl, Shift or Alt and then press the main key or mouse button to add modifiers. JEI keeps the combinations it supports itself |
| Press Esc or Delete while waiting for a key | Unbind |
| **Reset** on a row | Restore that action’s default key, including JEI’s default key combinations |
| Arrow keys, Tab, Shift+Tab | Select the previous or next item. Press Enter to start rebinding, Backspace to restore the default, Delete to unbind |
| Home, End, Page Up, Page Down | Jump to the start or end of the list, or page through it |
| **Vanilla** at the bottom | Open Minecraft’s own key binding screen; on returning you are still in the current list |

### Wheel and maps

Hold Y to open the wheel by default. When Xaero’s Minimap uses Y, the wheel temporarily uses K. If K is taken, J, backtick, F7 and F6 are tried in that order. If all are taken, the wheel is temporarily unbound. The panel shows the key actually in effect, while the game options still keep Y. The binding is restored once the minimap’s Y binding is moved away. A wheel key you set yourself and a manual unbinding are both kept.

### Optional mods

Under **Mods**, the two Xaero mods, Jade, JEI and Super Resolution each have their own entry when installed. Closing their settings screens returns you to Hyperion. Neither the Hyperion JAR nor the source package bundles these third-party mods.

| Version tested on Fabric 26.3 | Interaction |
| --- | --- |
| Xaero’s Minimap 26.6.3 | Y opens its settings. The minimap gets an outline in the accent color that follows the square, circular and enlarged modes. When Hyperion already shows coordinates, the duplicate coordinate line is left out, and HUD widgets avoid the map area while keeping manually saved positions. With the map in the top right corner, it makes way only when vanilla status effect icons are actually shown |
| Xaero’s World Map 1.47.3 | M opens the world map. The toolbar, compass, coordinates, biome and zoom information use the Hyperion style. Hyperion HUD widgets are hidden on the full-screen map |
| Jade 26.3.5 | By default follows the appearance of the HUD boxes. Jade’s own icons, text, position, scale, progress and fade in and out are kept. When it is at the default top center, it automatically avoids the music island and expiry alerts. **Mods → Jade** opens its native settings |
| MiniHUD 0.41.4 and MaLiLib 0.30.4 | Text in the top right corner moves down only when vanilla status effect icons are actually shown. When you switch to Hyperion’s **Details** list or turn status effects off, no space is reserved any more |
| JEI 31.24.0.132 | Inventory and recipe screens hide Hyperion HUD widgets, keeping JEI’s own search, bookmarks and recipe interaction |
| MezzConfig 0.7.6 and MezzConfig GUI 0.6.6 | Provide JEI’s native settings page. Without the GUI component, the JEI entry opens the filtered key binding list instead |
| Super Resolution 0.9.3-alpha.2+vulkan | **Mods → Super Resolution** opens its native settings |

### VoxLumen sidebar

With VoxLumen installed on a 26.4.x client, you can enter it from **Mods → VoxLumen ray tracing** or **Video settings → VoxLumen**. The panel docks on the left by default, and its title bar lets you switch sides, collapse it and open the native settings. Hold P to hide the sidebar temporarily and view the scene.

Click the VoxLumen card or the star next to the sidebar title to add the whole panel to **Favorites** and the quick wheel. The star is saved immediately, and canceling your graphics adjustments does not undo the favorite. After opening it from the favorite card, closing the panel returns you to the favorites page. After opening it from the wheel, closing the panel returns you straight to the game. When VoxLumen is not installed, the entry is hidden and the favorite record is kept.

The sidebar is generated from the installed version of VoxLumen. The current development build has ten categories: Upscale, Perf, Light, Volume, Surface, Water, Sky, Clouds, Lens and Color. The Upscale tab shows the estimated render resolution and the output resolution of the current algorithm. When the frame generation multiplier cannot be adjusted, the screen marks the fixed value or a disabled state.

The Color tab puts white balance, hue and saturation, and RGB channel gain on one screen, and the eight sliders use gradients to show the direction of adjustment. Exposure compensation is on the Lens tab, ranging from −4.0 to 4.0 EV in steps of 0.1 EV. Categories and available parameters may differ in older versions.

#### Libraries and settings

A version of VoxLumen that supports the management interfaces shows three fixed buttons above the category content. The management page follows the side the sidebar is on, and on returning your draft and current category are kept.

| Button | How to use it |
| --- | --- |
| Libraries | View the installation status of each DLSS and FSR component. You can switch the download source, download missing items or import trusted local DLLs. Progress and failure messages appear in the sidebar |
| Import | Pick a `.properties` preset from the local list, or choose a file from another location. You can also drag the file into the sidebar. Importing only updates the draft, and options the preset does not specify keep their values |
| Export | Enter a preset name; Chinese is allowed. The export includes changes not yet applied. Click **Save elsewhere…** to choose another directory. When a file with the same name exists, the original file is kept by default, and it is replaced only if you click **Replace** |

The default preset directory is `config/voxlumen/presets/` under the current instance. Press **F5** to refresh the list; arrow keys select presets. After importing, return to the sidebar to check the effect, then click **Apply** to write the VoxLumen config, or **Cancel** to discard the whole draft. Closing the sidebar does not delete exported files or installed libraries.

Hyperion does not include the libraries. VoxLumen is responsible for hardware support, download sources, file verification and reading and writing the config. If the installed version lacks the corresponding interfaces, the sidebar hides these management buttons.

#### Sidebar controls

| Input | Effect |
| --- | --- |
| Click a category on the left or press Ctrl + Tab | Switch category, keeping the draft and scroll position of the other categories. Add Shift to switch in reverse |
| Scroll over the category column on the left | When there are too many categories it scrolls on its own, and you can also drag the left column’s scrollbar. When all categories are visible, the mouse wheel switches categories. Hover to see the full name; a small dot marks unapplied changes |
| Click a submenu | Expand or collapse that group. When there is only a group with the same name, the controls are shown directly |
| Right-click a setting | Restore that item to the mod’s default |
| Click the reset button at the bottom left | Restore the current category’s defaults; you still need to apply |
| **Apply** or Ctrl + S | Save the changes on all pages through VoxLumen |
| **Cancel** or Esc | Undo the preview and go back. Pressing Esc while dragging cancels the drag first |

In a world, supported parameters can be previewed after you change an option or release a slider. Capacities that can only be adjusted from the main menu show a lock mark. To open the native settings, apply or cancel the draft first. If the interface cannot be read, you are returned to the native page automatically. Developers can refer to the [menu integration notes](../docs/VoxLumen.en.md).

## Settings reference

Click the star next to a title to change what appears on the **Favorites** page and in the wheel. Entries on the **Game** and **Mods** pages that open a screen directly can also be favorited; when opened from the wheel, closing the screen returns you straight to the game. Hover over a favorite or search result to see its original category on the bottom bar. After the favorites are emptied, you can click **Browse**. Hyperion’s built-in minimap and dynamic crosshair have been removed, and the crosshair is left to vanilla. Related favorites from old versions are filtered out automatically, and old config fields are cleaned up at the next normal save.

| Category | Contents |
| --- | --- |
| HUD → Basics | Frame rate, Extended FPS, Latency, Speed, Privacy mode, Only in screenshots. Extended FPS shows, below the frame rate, the average over the last 60 seconds and the frame rate of the slowest 1% and 0.1% of frames |
| HUD → World | Coordinates, Direction, World clock, Sunset timer, Biome |
| HUD → Style | HUD scale, HUD opacity, Alignment, the Jade frame switch, and HUD and Jade frame styles |
| Survival → Gear & HP | Main-hand durability, Health and food, Durability alert and Alert threshold |
| Survival → Status effects | Status effects, Status effect style, Status effect alert and Alert lead time |
| Game assists → View | Custom gamma, Gamma level, Steady lights, Steady night vision, No view bobbing, No damage tilt and No pumpkin overlay |
| Game assists → Explore | Low health, Heart limit, Low air, Hunger warning, Portal coordinates and Hold to zoom |
| Game assists → Items | Tool protection, Durability limit, Confirm drops, Single placement, Item total and Free slots |
| Music | Album art, Playback progress, Lyrics offset, Local lyrics and Online lyrics |
| Interface | Panel material, Accent color, Transparency, background, Animations and text |
| Key binds | All registered key bindings shown continuously by category, with search and rebinding |
| Mods | Installed compatible mods. With Mod Menu installed, the **More** page lists other mods with config screens by name, and **Mod Menu** at the bottom opens its mod screen. Mods whose config is hidden in Mod Menu are not listed |
| Game | The game’s **Options** button opens this page. **Vanilla** at the bottom opens Minecraft’s own options, which include settings such as language, resource packs and skin. **Video settings** opens the page the game currently uses, for example the Sodium settings when Sodium is installed. With Iris installed, **Shader packs** also appears here |

**Reset** restores only the settings of the current subpage.

Scrollbars stretch only their middle section; the rounded ends of the slider and track keep a fixed ratio. In the layout editor, a thin white box means hovered, and a border in the accent color with four corner marks means selected. **Snap** uses its own switch. Toolbar buttons take effect when released on the same button; move off and release to cancel. Scrolling over the toolbar or its status hint does not scale the widgets behind it.

### HUD frames and Jade

Under **HUD → Style**, open **HUD frame style** or **Jade frame style**. Switch the object being edited on the left, and use the sun and moon on the right to switch the preview lighting.

Click the title of a color row and the color picker on the left shows that color. First drag the color bar to choose the hue, then adjust saturation left and right and brightness up and down in the square. You can also click a preset swatch, or click the color value beside it and enter `#RRGGBB`. The corner radius can be set from 0 to 15 px, and the border width from 0 to 3 px in steps of 0.25 px. A width of 0 hides the border.

Frame opacity controls the background color, border and shadow together. Border opacity and shadow opacity can each be fine-tuned. For the HUD you can also change the main text color; status hint colors, expiry alerts and the music island keep their original colors. Old configs keep their existing opacity and Jade switch.

| Jade mode | Effect |
| --- | --- |
| Native | Uses Jade’s own theme, the same as turning off the **Jade frame** switch |
| Match HUD | The default mode. The frame stays in sync with the HUD, and Jade draws the text and icons |
| Custom | Copies the appearance from the HUD the first time. Switching to another mode and back still keeps the last custom settings |

Drag a slider or fine-tune with the mouse wheel, and right-click to restore a single item’s default. **Defaults** at the bottom left affects only the current object. Click **Done** to save both pages together, or **Cancel** to discard this change. Without Jade installed, you can still preview and save its style.

## Music island

Play music after entering a world. When a Windows player exposes a media session to the system, the music island shows the current track and follows its progress. It collapses when the player is paused. The album art, synced lyrics and the progress bar at the bottom can each be turned off. Turning off the album art does not stop lyric syncing.

### Getting synced lyrics

1. Under **Music**, turn on **Music island** and **Synced lyrics**. Local LRC files are matched first, then the player’s dynamically updated media subtitle or publicly exposed desktop lyrics text is tried.
2. If the system returns only the song title and artist, you can turn on **Online lyrics**. Candidate versions are filtered by song title, artist and track length, to avoid as far as possible mixing up lyrics between the original, live, cover and remix versions. When there is no matching timeline, the song title and artist continue to be shown.
3. During playback, check the **Synced lyrics** card to confirm whether the source is a local LRC, the player or LRCLIB. No match, only untimed text, instrumental, missing progress and network failure show different states. A network failure is retried later, and when the service rate-limits, the server’s retry time is respected.
4. Click **Local lyrics** at the top of the page or press Ctrl+O to open `config/hyperion/lyrics` in the instance. You can also drag an existing LRC onto the Hyperion panel. File names can be `Artist - Title.lrc`, `Title - Artist.lrc` or `Title.lrc`, and files with the same name are not overwritten. UTF-8, UTF-16 with BOM and GB18030 are supported, with a limit of 2 MiB per file.
5. The lyrics offset can be adjusted by up to 5 seconds either way, in steps of 100 milliseconds; positive values bring lyrics earlier and negative values delay them. Precise syncing requires the player to provide the correct playback position.

### Network and privacy

- Public test builds have **Online lyrics** off by default. When it is on, LRCLIB is queried over HTTPS with the song title and artist only when a supported music player is detected and neither local files nor the player have provided lyrics. The network service sees the normal request connection information. The track length stays on your computer for comparison. Cover art, file paths, album, account, game world, player information and server address are not sent.
- Results are cached only in memory, keeping at most 32 queries. Changing songs and pausing cancel old tasks. Turning off online lyrics, turning off lyrics, leaving the world or turning on **Privacy mode** stops lookups and clears the match cache. Privacy mode also collapses the whole music island. When **Only in screenshots** is on as well, the music island and online lyrics work as usual and simply do not appear in screenshots. Requests already sent cannot be recalled.
- Networking runs on a separate background thread. It uses the launcher’s network selection, or the manual HTTPS proxy configured in Windows and its exception list. It does not change the system’s or the JVM’s global proxy settings and needs no player login information. The music island does not control the player or download audio.
- Platforms other than Windows can still use Hyperion’s other features. Players such as QQ Music and NetEase Cloud Music need to provide a media session to Windows. Desktop lyrics drawn by the player’s own custom interface may not be directly readable. Library coverage and service availability affect online results.

## Layout and HUD widgets

| Input | Effect |
| --- | --- |
| Favorites → Edit layout | Drag the widgets that are turned on. Vanilla items show previews, and third-party layers indicate their current capture state |
| Layers button above the toolbar | Open a scrollable list to select hidden, overlapping or very small widgets. Once selected, the button shows the widget’s name and size |
| Drag any corner of the selection box | Scale proportionally with the opposite corner fixed. Press Esc while dragging to cancel; after releasing, press Ctrl+Z to undo in one step |
| Mouse wheel or the plus and minus buttons on the toolbar | Scale a widget on its own, from 50% to 200%. Detail Armor Bar’s armor bar and durability HUD can go to 300%, Jade is 20% to 200%, MiniHUD is 20% to 300%, and Xaero’s Minimap is 55 to 250 |
| Arrow keys | Move by 1 layout unit each time, or 10 while holding Shift |
| Alt drag | Temporarily skip snapping to edges and center lines |
| Tab, Ctrl+Z | Switch the selected widget, undo this edit |
| Right-click, Backspace | Restore the selected widget to its default position and scale |
| Enter or Save | Write the layout; press Esc to leave and discard this draft |

The editor reads the HUD layers registered with Fabric. Even if a widget has not been shown yet, or hides itself automatically once settings are open, you can select it from the layer list or with Tab, then move, scale and save it. Infrequent previews such as the spectator menu and the demo timer expand when selected. When screen space is small, you can call up the player list and the title and subtitle from the list.

Temporarily hidden widgets are redrawn preferably from the text, items, textures and progress bars recorded during this game session. Previews are cached only in memory and cleared when you switch worlds, stale textures are evicted automatically, and privacy screenshots skip the editor. Vanilla widgets use game textures and sample data. Third-party layers are not passed off as the real interface with guessed styles. [Examples that mods provide for the layout editor](#adding-huds-from-other-mods) are shown until the real content is captured. If a layer has no example and has not yet been drawn in the game, selecting it shows a **Waiting** hint; let the content appear once on the normal game screen and Hyperion automatically records the supported text, items, textures and progress bars. There is no need to call other mods’ drawing callbacks again. If a widget uses custom drawing that cannot be cached, the list marks it **Size only**; you can still move and scale it by its measured bounds, but no snapshot of its appearance can be shown. Some status bars, boss bars or hints appear only in particular situations; you can go back to the game, trigger one once, and then open the editor.

The following are not taken over: the crosshair, full-screen effects such as the pumpkin overlay, the sleep overlay, the chat box (after moving it, link click positions would no longer line up), and waypoints that move with the world. Elements containing picture-in-picture content such as maps and entity models are detected and skipped automatically, because this kind of picture does not follow the offset and would come apart when moved. The gauges of ElytraHud3 are spread around the screen by default and cannot be moved as a whole; when only some gauges are turned on, they appear in the editor only after you have flown once. Apart from the mods that are specifically adapted, HUDs not drawn through the Fabric interface are not in the editor either.

With Xaero’s Minimap installed, you can move and scale the minimap in the editor. While editing, a placeholder box stands in for the map, and on saving, the position and size are written to Xaero’s own config. The size uses Xaero’s values, is automatic if never adjusted, and right-click restores the top left corner and automatic size. It cannot be scaled when the server specifies the map size.

With Jade installed, its info box can be moved and scaled in the editor. While editing, Jade shows sample content, and on saving, the position and size are written to Jade’s own config, so the two always agree. Right-click restores top center and 100%. It is not listed when the box is turned off in Jade.

With MiniHUD installed, its info lines can also be moved and scaled in the editor, and on saving they are written to MiniHUD’s own alignment, offset and font scale. The screen is divided into three equal parts both horizontally and vertically; whichever cell the center of the info lines falls in, they are aligned to the corresponding corner, edge or center, and stay there after the window is resized. When centered, MiniHUD can only offset left and down, so a position right of center becomes right-aligned, and a position above center becomes top-aligned. Right-click restores the top left corner and 50%. In the top right corner, the text still moves down only when vanilla status effect icons are actually shown; the editor shows the position without the downward shift. It is not listed when the main switch is off in MiniHUD.

The hotbar, health, armor, hunger, air, mount health, experience bar and held item name are one unit in the editor and are moved and scaled together. AppleSkin’s hints, and mod content stacked above them through the Fabric status bar interface, move with them. The offhand slot is drawn outside the frame, so it may go off screen when placed against an edge. If never moved, it keeps the vanilla position exactly.

With Detail Armor Bar Reconstructed installed, the armor bar follows the hotbar by default. Once you pin the armor bar elsewhere in that mod’s editor, it no longer follows, and you can move and scale it on its own in Hyperion’s editor; right-click makes it follow the hotbar again. Its durability HUD can also be edited when turned on. Both are written to that mod’s own config on saving.

The clock shows Overworld time. The countdown is estimated from the standard day-night cycle and the current tick rate, and is not shown in fixed-time dimensions.

## Alerts and privacy

- **Alerts** appear by default when the durability of the main hand, offhand or armor is at 10% or less, and when a visible status effect has 10 seconds or less left. The two thresholds and switches are set independently.
- **Privacy mode** must be turned on before taking a screenshot. While it is on, only vanilla elements such as the hotbar, health, experience, crosshair and status effect icons, plus already open screens, are kept. All of Hyperion’s information and alerts, the music island, the vanilla chat HUD, scoreboard, player list, titles, boss bars, action bar messages, F3 debug text, and the HUDs of other mods such as MiniHUD are put away, and Xaero’s Minimap and in-world waypoints are hidden too. An already open full-screen map, the chat input screen, server menus, other text in the world, system notifications and content other mods draw themselves may still leak information. Check the picture before taking a screenshot. While hidden, pressing F3 does not open the debug screen and only shows a popup explaining why; the same goes for the F3+1 to F3+4 charts. Other key combinations such as F3+B and F3+C work as usual.
- **Only in screenshots** is off by default and requires privacy mode to be on as well. Everything shows normally the rest of the time. When you press F2 or use Fabrishot, the screenshot keeps only vanilla elements such as the hotbar, health, experience and crosshair, the hand and already open screens, and hides F3, the chat box, scoreboard, system notifications, player names, the Xaero maps, Hyperion information and other mods’ HUDs.
  - Screen recording, streaming and system screenshots such as Win+Shift+S read the screen directly and are **not protected**. When you need protection for these, turn this switch off and use permanent hiding instead.
  - The picture flickers briefly at the moment of the screenshot: one frame for F2, and about three frames by default for Fabrishot.
  - An already open chat input screen still shows chat content. A few mods neither use Fabric’s HUD interface nor respect F1, and their content may still appear in screenshots.

## Game assists

Assist switches are off by default. **Reset** resets only the switches and sliders of the current tab, keeping other tabs, favorites, layouts and key bindings.

### View

The gamma level is preset to 200% and can be adjusted from 0–1500%. After you enter a world, dragging the slider temporarily fades out the rest of the interface; releasing enables and saves it, and pressing Esc while dragging cancels. Clicking the minus or plus adjusts by 1 percentage point each time. After selecting the slider with Tab, the left and right arrow keys also fine-tune it, by 10 percentage points each time while holding Shift. Turning off **Custom gamma** restores the game’s brightness and keeps the slider value.

Under vanilla lighting, 0–100% corresponds to vanilla brightness, and higher values gradually brighten dark areas. **Steady lights** reduces the random flicker of vanilla block light sources. **Steady night vision** keeps an existing night vision effect steady during its last 10 seconds, and the effect ends on time. **No view bobbing** and **No damage tilt** read and write vanilla’s View Bobbing and Damage Tilt directly, so they always match the vanilla settings. When you turn off **No damage tilt** or reset the page, damage tilt that had been disabled is restored to 100%. **No pumpkin overlay** hides only the first-person overlay when wearing a carved pumpkin; powder snow frost and other items’ custom overlays show as usual.

The gamma assist acts on the vanilla lighting pipeline. Renderers with their own lighting may not use vanilla brightness, and the actual picture depends on the renderer.

### Explore

- **Low health** counts absorption health. The threshold can be 1–10 hearts, preset to 4 hearts. **Low air** triggers when underwater air is at 25% or less, and **Hunger warning** triggers when the food level drops to 6 points or less. The hints are put away automatically after recovery, and there are none in Creative and Spectator modes.
- **Portal coordinates** converts X and Z to the other dimension from your current position: divide by 8 from the Overworld to the Nether, multiply by 8 the other way, with negative numbers rounded down. The coordinates are for estimating where to build a portal; where you actually arrive also depends on the terrain and nearby portals. They are hidden in privacy mode, with reduced debug info and in other dimensions.
- **Hold to zoom** reuses WI Zoom’s key. Without WI Zoom installed, you can bind a key for the built-in 4× zoom; it is unbound initially. Releasing the key restores the view.

### Items

- **Tool protection** stops mining when a digging tool’s remaining durability reaches the threshold or the next dig might break the tool. The threshold is 1–32 points, preset to 3, judged by the tool’s raw durability. The protection applies only to mining and does not cover attacking or right-click use.
- **Confirm drops** protects the drop key for the held item during gameplay. The item is dropped only if you release and press again within 1.5 seconds, and single items and whole stacks are confirmed separately. Switching slots or items requires confirming again. Dropping in the inventory and containers is unchanged.
- **Single placement** limits continuous placing when you hold the use key with a block in hand; press the key again to continue building.
- **Item total** adds up the items in the main inventory, hotbar and offhand that can stack with the main hand item. **Free slots** counts only the 36 slots of the main inventory and hotbar, and changes color when 3 or fewer are left.

Click **Edit layout** from **Explore** or **Items** to move and scale, individually, the three alerts that are turned on, the portal coordinates, the item total and the free slots. Alerts that have not triggered also have edit previews.

## Favorites and wheel

Click the star next to a setting’s title to favorite or remove it; you can also press F while a card is selected. Favorites are empty on a first installation. Click **Browse** to choose frequently used features, and your favorites are synced to the wheel. Hold the wheel key, move toward an item and release. Switches toggle directly, and fine-tuning items open the corresponding control. Release at the center or press Esc to cancel. With more than eight items, the mouse wheel turns pages. Keys can be changed on the **Key binds** page, and you can also bind separate keys for editing the layout and for privacy mode.

## Appearance and compatibility

- A neutral charcoal base color, with a choice of classic dark or liquid glass material. Adjust transparency, background dimming, blur, animations and six accent colors. Hold P or the eye button to preview the game.
- **Interface → Maps** can turn off the minimap and world map styles separately and restore Xaero’s original appearance. Map data and waypoints are still managed by Xaero.
- Search with Ctrl+F or slash, and right-click to restore a single setting. Resetting a page needs confirmation; layouts and favorites are kept independently.
- Local preferences are stored in `config/hyperion.properties`. Key bindings are saved by Minecraft itself.
- Quit the game and back up the old files first, then put the `+mc26.3.jar` or `+mc26.4.jar` that matches your game version into the current instance’s `mods` folder. When upgrading, disable the old version and keep only one Hyperion enabled.

## Adding settings from other mods

Other mods can put their own settings on the **Mods** page. Declare the client entrypoint `hyperion:settings` in `fabric.mod.json`, implement `dev.hyperion.api.HyperionSettings`, and return settings created with `HyperionSetting.toggle`, `slider` or `choice`.

```java
public final class MySettings implements HyperionSettings {
    @Override public List<HyperionSetting<?>> settings() {
        return List.of(HyperionSetting.slider("radius", "Range", "Search radius", 1, 16, 8,
            () -> MyConfig.radius, value -> MyConfig.radius = value, value -> value + " blocks", MyConfig::save));
    }
}
```

Hyperion does not store these values, nor does it rewrite other mods’ config files directly. Reading, writing and saving to disk are all done by the functions the mod provides.

### Adding HUDs from other mods

Mods that show content on screen can provide a preview for the layout editor. Widgets registered with Fabric’s `HudElementRegistry` can already be moved and scaled, but until one has appeared in the game once, the editor does not know its position, size or appearance. Declare the client entrypoint `hyperion:hud` in `fabric.mod.json` and implement `dev.hyperion.api.HyperionHud` to let players preview and adjust the widget before it first appears. Use one entrypoint per widget, with the same `id` it is registered with.

```java
public final class MyHud implements HyperionHud {
    @Override public Identifier id() { return Identifier.fromNamespaceAndPath("mymod", "status"); }
    @Override public String title() { return "Status"; }
    @Override public int width() { return 90; }
    @Override public int height() { return 30; }
    @Override public int x(int screenWidth) { return 10; }
    @Override public int y(int screenHeight) { return screenHeight - 80; }
    @Override public void preview(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, 90, 30, 0xff204060);
        graphics.text(Minecraft.getInstance().font, "Example", 6, 11, -1);
    }
}
```

`x` and `y` are the default position, and all values are in pixels after GUI scaling. The preview is drawn from `0, 0`; use fixed example content. Once the widget has appeared, the editor switches to its measured position and size and the captured image, and keeps using the example if the image cannot be captured. If an example throws an error, only that example is disabled and other widgets are not affected. Examples are also shown in **Privacy mode**, so do not draw the player’s real information. Hyperion stores the position and scale and does not write them to the mod’s config. Only Hyperion reads this entrypoint, so the class is not loaded when Hyperion is not installed.

## Building

The mod icon and in-game notifications keep using the H with the slanted crossbar from the HYPERION wordmark. The icon, the wordmark and the interface atlas share `tools/wordmark.svg`. When updating the logo, run `node tools/brand.cjs` first, then `python tools/paint.py`. Regenerating only the glyph set does not overwrite the mod icon.

In the project directory of the source package, run `./build.ps1` with PowerShell 7. Use `-Instance` to specify a Fabric instance with the same directory structure as the current PCL version folder, and `-Jdk` to specify JDK 25. The build reads the game and Fabric dependencies on your computer and outputs to the build directory. JNA uses the version that ships with the game.

Fonts, textures and icons are provided with the source. You need Python, Pillow, NumPy, fontTools, the Noto Sans SC variable font, Node, lucide-static and @resvg/resvg-js only when modifying assets. See src/main/resources/assets/hyperion/ui for the font and icon licenses.

## License

Hyperion’s own code is licensed under [LGPL-3.0-only](../LICENSE). The ported Modern UI components, fonts and icons keep their respective licenses; see the [third-party component notes](../README.en.md#license).
