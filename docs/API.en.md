# Hyperion public API

[简体中文](API.md)

Other Fabric client mods can integrate with Hyperion through three entrypoints. All interfaces are in the `dev.hyperion.api` package. Every other package is internal and may change at any time.

| Entrypoint | Interface | Purpose | Minecraft |
| --- | --- | --- | --- |
| [`hyperion:settings`](#settings) | `HyperionSettings` | Show toggles, sliders and choices on the **Mods** page | 1.20 and later |
| [`hyperion:pages`](#pages) | `HyperionPage` | Add a card to the **Mods** page that opens your own screen | 1.20 and later |
| [`hyperion:hud`](#hud-previews) | `HyperionHud` | Let the layout editor preview a HUD before it first appears | 1.21.6 and later |

`hyperion:hud` was added after 0.2.0-beta.6. Hyperion is still in beta. This document is updated whenever the API changes.

## Getting started

Add the Hyperion JAR that matches your game version as a compile-only dependency. Do not bundle the `dev.hyperion.api` classes in your mod.

```groovy
dependencies {
    // Minecraft 26.1 and later
    compileOnly files("libs/hyperion-<version>+mc26.4.jar")
    // Minecraft 1.20 to 1.21.11
    // modCompileOnly files("libs/hyperion-<version>+mc1.21.11.jar")
}
```

Declare the entrypoints you need in `fabric.mod.json`. Each entrypoint can list several classes.

```json
{
  "entrypoints": {
    "hyperion:settings": ["com.example.mymod.MySettings"],
    "hyperion:pages": ["com.example.mymod.MyPage"],
    "hyperion:hud": ["com.example.mymod.MyHud"]
  }
}
```

Only Hyperion reads these entrypoints. The classes are not loaded when Hyperion is not installed, so it does not need to be a required dependency. Keep these classes separate, and do not refer to them from the rest of your mod.

### Common rules

- All methods are called on the client thread (the render thread). Methods marked **every frame** must not access files or the network, or do any slow work.
- Titles and descriptions are plain text and shown as they are. To translate them, return `Component.translatable("…").getString()`. Do not start them with `@`, a prefix Hyperion uses internally.
- When your code throws an exception, Hyperion writes it to the log and keeps running. The log entry contains `Hyperion client integration`.

## Settings

`HyperionSettings` returns a list of settings to show on the **Mods** page. Your mod stores the values. Hyperion keeps no copy and never rewrites your config file directly.

```java
public final class MySettings implements HyperionSettings {
    @Override public List<HyperionSetting<?>> settings() {
        return List.of(
            HyperionSetting.toggle("enabled", "Radar", "Show the radar on screen", true,
                () -> MyConfig.enabled, value -> MyConfig.enabled = value, MyConfig::save),
            HyperionSetting.slider("radius", "Range", "Search radius", 1, 16, 8,
                () -> MyConfig.radius, value -> MyConfig.radius = value, value -> value + " blocks", MyConfig::save),
            HyperionSetting.choice("shape", "Shape", "Outline of the radar", List.of("round", "square"), "round",
                () -> MyConfig.shape, value -> MyConfig.shape = value,
                value -> value.equals("round") ? "Round" : "Square", MyConfig::save));
    }
}
```

| Factory method | Type | Requirements |
| --- | --- | --- |
| `toggle` | On/off switch | None |
| `slider` | Whole-number slider | `min` is less than `max`, both ends can be selected, and `initial` is within the range |
| `choice` | One of several values, each a step on a slider | At least two distinct values, none of them `null`, with `initial` in the list |

| Parameter | Description |
| --- | --- |
| `id` | Lower-case letters, digits, `.`, `_` and `-` only, unique within your mod. Favorites are saved by it, so do not change it after a release |
| `title`, `description` | Title and description of the card |
| `initial` | Default value, restored by right-clicking the card |
| `reader` | Returns the current value. Called **every frame**. Do not return `null` |
| `writer` | Applies a new value. Not called when the value has not changed |
| `format` | Turns the value into the text shown. Called **every frame** |
| `saver` | Called right after `writer` to save your config. It may throw `IOException` |

- `settings()` is called again each time the panel opens, so the list can depend on the current state.
- Dragging a slider only updates the display. The value is written and saved once, on release. The buttons at both ends write on every click.
- If `reader` throws an exception or returns `null`, or the current value of a `choice` is not in the list, the last value read is shown, or the default if there is none. The player can still pick a new value.
- If `writer` or `saver` throws an exception, the panel shows “Couldn’t apply. Check the log.”
- Invalid arguments throw `IllegalArgumentException` or `NullPointerException`. If an exception leaves `settings()`, none of the settings from that class are shown.

## Pages

`HyperionPage` adds a card to the **Mods** page that opens your screen. It suits complex settings that you draw yourself.

```java
public final class MyPage implements HyperionPage {
    @Override public String title() { return "My mod"; }
    @Override public String description() { return "Open all settings"; }
    @Override public Screen create(Screen parent) { return new MyConfigScreen(parent); }
}
```

- `title()` and `description()` are read each time the panel opens. Neither may return `null`.
- `create` is called on every click. Return a new screen, never `null`. `parent` is the Hyperion panel, so go back to it when your screen closes.
- Page cards cannot be added to favorites and do not appear on the wheel.

## HUD previews

HUD widgets registered with Fabric’s `HudElementRegistry` can be moved and scaled in the layout editor without any integration. Until a widget has appeared in the game once, however, the editor does not know its position, size or appearance and can only show **Waiting**. Implement `HyperionHud` to provide an example, so that players can preview and adjust the widget in advance.

Use one class per widget.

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

| Method | Description |
| --- | --- |
| `id()` | The identifier the widget is registered with in `HudElementRegistry`. It must not use the `minecraft` namespace or repeat another one |
| `title()` | Name shown in the editor. Must not return `null` |
| `width()`, `height()` | Size of the widget, from 1 to 4096 |
| `x(screenWidth)`, `y(screenHeight)` | Position of the top-left corner before the player moves it. The arguments are the width and height of the screen |
| `preview(graphics)` | Draws the example starting at `0, 0`. Stay within the size above |

- All values are in pixels after GUI scaling.
- `id()` is read only once. The other methods may be called **every frame** while the editor is open, including on the title screen, where there is no world or player.
- Use fixed example content in `preview`. It is also shown in **Privacy mode**, so do not draw the player’s real information.
- If `preview` changes the transformation matrix or the scissor area, restore it before returning.
- Once the widget has appeared, the editor uses its measured position and size and the captured image instead. If the image cannot be captured, the example is still used.
- If any method throws an exception, or the size is invalid, that example is disabled until the game restarts. The widget goes back to **Waiting** and can still be adjusted.
- Hyperion stores the position and scale chosen by the player and applies them when the widget is drawn. They are not written to your config, and `x` and `y` do not need to account for them.

The following widgets do not appear in the editor, and providing an example has no effect: widgets not registered with `HudElementRegistry`, widgets that fill the screen, widgets whose namespace starts with `xaero` or whose path contains `waypoint`, and widgets with picture-in-picture content such as entity models.

## Class names in different Minecraft versions

The examples in this document are for Minecraft 26.1 and later. With Mojang’s official mappings, a few names differ in older versions. The methods and their meaning stay the same.

| Minecraft | Drawing class | Drawing text | Identifier |
| --- | --- | --- | --- |
| 26.1 and later | `GuiGraphicsExtractor` | `text` | `Identifier` |
| 1.21.11 | `GuiGraphics` | `drawString` | `Identifier` |
| 1.21.6 to 1.21.10 | `GuiGraphics` | `drawString` | `ResourceLocation` |

Minecraft 1.20 to 1.21.5 does not read `hyperion:hud`. Declaring it there causes no error.
