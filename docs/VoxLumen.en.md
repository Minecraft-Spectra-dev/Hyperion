# VoxLumen menu integration

[简体中文](VoxLumen.md)

Hyperion’s 26.4.x client supports five kinds of elements. Top-level menus appear on the left of the panel, and submenus correspond to collapsible groups within a page. Each group contains toggles, numeric sliders and multiple-choice options, in the order taken from VoxLumen. When there is only one group with the same name as the tab, the sidebar shows the controls directly. Standalone controls and submenus under a top-level menu can be interleaved.

The panel docks on the left by default and can be switched to the right side. The category column shows at most ten categories at once, and beyond that it can be scrolled independently. When there is only one category, the left column is hidden. You can provide a short name by appending `.short` to the translation key of a top-level menu, for example `voxlumen.page.quality.short`. If none is provided, the built-in short name or the original name is used. The full name can be seen on hover.

## Current integration

Favorites and the quick wheel share the `voxlumen` entry, and the current menu is read again every time it is opened. The star only updates Hyperion preferences. VoxLumen’s preview, reset and apply are handled independently. The Color tabs of 0.1.6 and 0.1.7 keep using the native menu discovery mechanism. `grading.exposureTenths` counts tenths of an EV: the UI shows the value converted to EV, while the config and the preview keep the raw integer.

The paged version of VoxLumen can be used directly. When Hyperion opens the sidebar, it creates separate settings pages on the client thread and reads the `voxlumen.page.*` categories, native cycle buttons, sliders and translation keys. All pages share one draft. Options use the real stored values, and the third sampling choice can be 4. Nested config entries such as water waves and clouds are told apart by their full paths. Older versions without category pages use the [compatibility layout](../hyperion/src/mc26.4/resources/assets/hyperion/compat/voxlumen.json) and that version’s config parser. Parameters that are invalid or cannot be safely identified are not written. When the sidebar cannot be built, the native settings page is kept.

When the descriptor file still uses the old categories and the native screen provides more categories and `voxlumen.section.*` groups, Hyperion tries to match the two menus by stored property. Control ranges, default values, preview permission and the main menu restriction are still taken from the descriptor file. Declared options that are not matched are moved to **More**. When there are not enough matches or a property is duplicated, the original descriptor file layout is kept.

If you keep using the current `SettingsScreen`, keep the translation key of each category button as `voxlumen.page.<page ID>` and the name of each cycle button as `voxlumen.<property name>`, and have each slider provide `key`, `min`, `max`, `step` and `unit`. Boolean cycle buttons are shown as toggles, and other cycle buttons are shown as a group of options from which one is selected. If you replace the native components, add sets in which several items can be checked at once, or need to specify exactly which settings can be previewed, using the descriptor file below is recommended.

## Libraries and config management

Libraries and import/export are fixed toolbar actions, independent of the menu descriptor file. Hyperion gets the current sidebar’s config draft through VoxLumen’s `HyperionPanel.Host`. The toolbar is shown only when the host interface, preset reading and writing, and library management are all available. Versions without these interfaces can still use the dynamic menus.

- **Libraries** reuses the real buttons, status, progress and callbacks of `LibraryDownloadScreen`. Hyperion rearranges and draws the buttons in the sidebar, and VoxLumen is responsible for the download, local import and apply flows. Hyperion takes over only the management pages and missing-component prompts opened from the Hyperion sidebar.
- **Presets** use `PresetTransfer` and `PresetPicker`. The local list reads `config/voxlumen/presets/*.properties` asynchronously, and handing off to the system file picker is also supported. Export uses a snapshot of the current draft, and overwriting a file with the same name is left to the existing confirmation flow. After a successful import, only **Apply** writes to the current game config.
- **The compatibility boundary** includes the methods that handle the host draft, buttons, status and presets. When changing these interfaces, also check `VoxTools`, `VoxLibraryDock` and the corresponding optional Mixins. If the library layout cannot be recognized, VoxLumen’s own management page is kept.

## Optional explicit descriptor

To be independent of the native screen implementation, VoxLumen can provide a UTF-8 file `assets/voxlumen/hyperion/settings.json` in its own JAR. This is an optional interface provided by Hyperion. The existing paged version does not need to add the file. When it is provided, Hyperion binds only the options declared in the file. By default they are shown in array order, and when the native screen has already split the categories more finely, they are reordered according to the rules above. Server resource packs cannot override it.

```json
{
  "version": 1,
  "menus": [
    {
      "id": "render",
      "label": "voxlumen.page.quality",
      "groups": [
        {
          "id": "tracing",
          "label": "voxlumen.lighting",
          "options": [
            {"id": "handLighting", "type": "toggle", "label": "voxlumen.handLighting", "preview": true},
            {"id": "bounces", "type": "slider", "label": "voxlumen.bounces", "min": 1, "max": 5, "step": 1, "preview": true},
            {"id": "samples", "type": "choice", "label": "voxlumen.samples", "values": [1, 2, 4], "preview": true}
          ]
        }
      ]
    }
  ]
}
```

| Field | Convention |
| --- | --- |
| `id` | Top-level menu IDs are unique, and submenu IDs are unique within their page. A control ID corresponds to a record component path of `dev.voxlumen.Config`, such as `clouds.height`, and each path is bound only once |
| `label`, `hint` | The name and the optional hover description of a control use translation keys from the game’s language files. A missing description uses `voxlumen.hint.<id>`. When the `label` of a submenu is `""`, that run of controls is shown directly in its original order |
| `toggle` | Binds a Boolean value |
| `slider` | For numeric types. Specify finite `min` and `max` and a positive `step`; `unit` can be added. Steps start from the minimum value, and negative values and decimals are supported |
| `choice` | Single selection for single-value fields. For `List<T>` or `Set<T>` fields, several items can be selected at once. Enums may omit `values`. Others use an array of values, or write each item as `{"value": 2, "label": "voxlumen.strength.2", "hint": "voxlumen.hint.denoise"}`. Enums store the constant name |
| `preview` | Off by default. When explicitly enabled, the draft is temporarily supplied to the renderer while in a world. Enable it only for parameters that can be hot-swapped |
| `titleOnly` | Off by default. Enable this flag when operation is allowed only in the main menu. It suits resources that are allocated on entering a world |

## Config lifecycle

Keep the public static methods `Config.current()`, `Config.defaults()` and `Config.apply(Config)` and the public record constructor. Default values are those of `defaults()`. The paged version maps stored properties and nested fields through `properties()` and `parse(Properties)`. When Apply is clicked, the preview is removed first, then the current config is read, only the modified fields are merged, and `apply` is called once. The preview is cleaned up on cancel or on leaving the page. When saving throws an exception or returns `false`, the sidebar keeps the draft so that you can retry.
