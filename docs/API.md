# Hyperion 公开接口

[English](API.en.md)

其他 Fabric 客户端模组可以通过三个入口点接入 Hyperion。接口都在 `dev.hyperion.api` 包中，其他包属于内部实现，可能随时改动。

| 入口点 | 接口 | 用途 | Minecraft |
| --- | --- | --- | --- |
| [`hyperion:settings`](#设置) | `HyperionSettings` | 在「模组设置」页显示开关、滑块和多选项 | 1.20 及以上 |
| [`hyperion:pages`](#页面) | `HyperionPage` | 在「模组设置」页添加一张打开自定义界面的卡片 | 1.20 及以上 |
| [`hyperion:hud`](#hud-预览) | `HyperionHud` | 让布局编辑器在 HUD 首次显示之前就能预览 | 1.21.6 及以上 |

`hyperion:hud` 在 0.2.0-beta.6 之后加入。Hyperion 仍处于测试阶段，接口有改动时会同步更新本文档。

## 开始接入

把与游戏版本匹配的 Hyperion JAR 作为仅编译时依赖。不要把 `dev.hyperion.api` 的类打包进自己的模组。

```groovy
dependencies {
    // Minecraft 26.1 及以上
    compileOnly files("libs/hyperion-<版本>+mc26.4.jar")
    // Minecraft 1.20 至 1.21.11
    // modCompileOnly files("libs/hyperion-<版本>+mc1.21.11.jar")
}
```

在 `fabric.mod.json` 中声明需要的入口点。每个入口点都可以填写多个类。

```json
{
  "entrypoints": {
    "hyperion:settings": ["com.example.mymod.MySettings"],
    "hyperion:pages": ["com.example.mymod.MyPage"],
    "hyperion:hud": ["com.example.mymod.MyHud"]
  }
}
```

只有 Hyperion 会读取这些入口点。没有安装 Hyperion 时不会加载这些类，因此无需把它设为必需依赖。请让这些类独立存在，不要在模组的其他代码中引用。

### 共同规则

- 所有方法都在客户端线程（渲染线程）调用。标有「每帧」的方法不要读写文件、访问网络或执行耗时操作。
- 名称和说明是普通文本，会原样显示。需要翻译时，请返回 `Component.translatable("…").getString()`。文本不要以 `@` 开头，这个前缀由 Hyperion 内部使用。
- 接口抛出异常时，Hyperion 会把它写入日志并继续运行，日志内容含有 `Hyperion client integration`。

## 设置

`HyperionSettings` 返回一组设置，显示在「模组设置」页。数值由你的模组保存，Hyperion 不留副本，也不会直接改写你的配置文件。

```java
public final class MySettings implements HyperionSettings {
    @Override public List<HyperionSetting<?>> settings() {
        return List.of(
            HyperionSetting.toggle("enabled", "启用雷达", "在屏幕上显示雷达", true,
                () -> MyConfig.enabled, value -> MyConfig.enabled = value, MyConfig::save),
            HyperionSetting.slider("radius", "范围", "搜索半径", 1, 16, 8,
                () -> MyConfig.radius, value -> MyConfig.radius = value, value -> value + " 格", MyConfig::save),
            HyperionSetting.choice("shape", "形状", "雷达的外形", List.of("round", "square"), "round",
                () -> MyConfig.shape, value -> MyConfig.shape = value,
                value -> value.equals("round") ? "圆形" : "方形", MyConfig::save));
    }
}
```

| 创建方法 | 类型 | 要求 |
| --- | --- | --- |
| `toggle` | 开关 | 无 |
| `slider` | 整数滑块 | `min` 小于 `max`，两端都可选，`initial` 在范围内 |
| `choice` | 多选一，每个选项占滑块的一格 | 至少两个互不相同的选项，不能为 `null`，`initial` 在列表中 |

| 参数 | 说明 |
| --- | --- |
| `id` | 只能使用小写字母、数字、`.`、`_` 和 `-`，在模组内保持唯一。收藏按它保存，发布后不要改动 |
| `title`、`description` | 卡片的标题和说明 |
| `initial` | 默认值，右键点击卡片时恢复 |
| `reader` | 返回当前值。**每帧**调用，不要返回 `null` |
| `writer` | 写入新值。值没有变化时不会调用 |
| `format` | 把数值转换为显示的文字。**每帧**调用 |
| `saver` | 紧接着 `writer` 调用，用来保存配置，可以抛出 `IOException` |

- 每次打开面板都会重新调用 `settings()`，因此可以根据当前状态返回不同的设置。
- 拖动滑块时只更新显示，松开后才写入并保存一次。点击两侧的按钮时，每次都会写入。
- `reader` 抛出异常、返回 `null`，或 `choice` 的当前值不在列表中时，显示上一次读到的值，没有时显示默认值。玩家仍可以选择新值。
- `writer` 或 `saver` 抛出异常时，面板提示「应用失败，请查看日志」。
- 参数不符合要求时会抛出 `IllegalArgumentException` 或 `NullPointerException`。异常从 `settings()` 传出时，这个类提供的设置都不会显示。

## 页面

`HyperionPage` 在「模组设置」页添加一张卡片，点击后打开你的界面。需要自己绘制的复杂设置适合用它。

```java
public final class MyPage implements HyperionPage {
    @Override public String title() { return "我的模组"; }
    @Override public String description() { return "打开完整设置"; }
    @Override public Screen create(Screen parent) { return new MyConfigScreen(parent); }
}
```

- 每次打开面板都会读取 `title()` 和 `description()`，两者都不能返回 `null`。
- 每次点击都会调用 `create`，请返回新的界面，不要返回 `null`。`parent` 是 Hyperion 面板，关闭界面时请返回到它。
- 页面卡片不能收藏，也不会出现在快捷轮盘中。

## HUD 预览

用 Fabric 的 `HudElementRegistry` 注册的 HUD 组件不需要接入，就能在布局编辑器中移动和缩放。但在游戏中显示过一次之前，编辑器不知道它的位置、大小和外观，只能显示「等待采集」。实现 `HyperionHud` 可以提供一份示例，让玩家提前预览和调整。

每个组件使用一个类。

```java
public final class MyHud implements HyperionHud {
    @Override public Identifier id() { return Identifier.fromNamespaceAndPath("mymod", "status"); }
    @Override public String title() { return "状态"; }
    @Override public int width() { return 90; }
    @Override public int height() { return 30; }
    @Override public int x(int screenWidth) { return 10; }
    @Override public int y(int screenHeight) { return screenHeight - 80; }
    @Override public void preview(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, 90, 30, 0xff204060);
        graphics.text(Minecraft.getInstance().font, "示例", 6, 11, -1);
    }
}
```

| 方法 | 说明 |
| --- | --- |
| `id()` | 与注册到 `HudElementRegistry` 时使用的标识符相同。不能使用 `minecraft` 命名空间，也不能重复 |
| `title()` | 在编辑器中显示的名称，不能返回 `null` |
| `width()`、`height()` | 组件大小，范围是 1 至 4096 |
| `x(screenWidth)`、`y(screenHeight)` | 没有移动过时左上角的位置，参数是屏幕的宽度和高度 |
| `preview(graphics)` | 从 `0, 0` 开始绘制示例，不要超出上面的大小 |

- 所有数值都使用界面缩放后的像素。
- `id()` 只读取一次。其他方法在编辑器打开时**每帧**都可能调用，包括标题屏幕，此时没有世界和玩家。
- `preview` 请使用固定的示例内容。它在「隐私模式」下也会显示，不要画出玩家的真实信息。
- 如果在 `preview` 中改变了变换矩阵或裁剪区域，结束前请恢复原状。
- 组件显示过之后，编辑器改用实测的位置、大小和采集到的画面。无法采集画面时仍使用示例。
- 任何方法抛出异常，或返回的大小无效时，停用这一份示例，直到重新启动游戏。组件恢复为「等待采集」，仍然可以调整。
- 玩家设置的位置和缩放由 Hyperion 保存，并在绘制时自动应用，不会写入你的配置。`x` 和 `y` 不需要考虑这些调整。

以下组件不会出现在编辑器中，提供示例也没有效果：没有用 `HudElementRegistry` 注册的组件、铺满屏幕的组件、命名空间以 `xaero` 开头或路径含有 `waypoint` 的组件，以及含有实体模型等画中画内容的组件。

## 不同 Minecraft 版本的类名

本文的示例适用于 Minecraft 26.1 及以上。使用 Mojang 官方映射时，旧版本中有几个名称不同，方法的数量和含义不变。

| Minecraft | 绘制类 | 绘制文字 | 标识符 |
| --- | --- | --- | --- |
| 26.1 及以上 | `GuiGraphicsExtractor` | `text` | `Identifier` |
| 1.21.11 | `GuiGraphics` | `drawString` | `Identifier` |
| 1.21.6 至 1.21.10 | `GuiGraphics` | `drawString` | `ResourceLocation` |

1.20 至 1.21.5 不读取 `hyperion:hud`，声明后也不会出错。
