# Hyperion

> [!note]
>
> Last Modified in [`0950d8d`](https://github.com/Minecraft-Spectra-dev/Hyperion/commit/0950d8d989ca9a128ecebe889f58615cc2c16d2c)

[![Hyperion 0.2.0-beta.6](https://img.shields.io/badge/Hyperion-0.2.0--beta.6-4576D8?style=flat&labelColor=273346)](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/tag/v0.2.0-beta.6)
![Minecraft 1.20 至 1.21.11、26.1 至 26.4.x](https://img.shields.io/badge/Minecraft-1.20--1.21.11%20%7C%2026.1--26.4.x-36865D?style=flat&labelColor=273346)
![Fabric](https://img.shields.io/badge/Loader-Fabric-B49259?style=flat&labelColor=273346)
[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-7662B5?style=flat&labelColor=273346)](LICENSE)

**交流群** 1077956280 · [版本记录](https://github.com/Minecraft-Spectra-dev/Hyperion/releases) · [反馈问题](https://github.com/Minecraft-Spectra-dev/Hyperion/issues)

Hyperion 是一款 Fabric 客户端模组。用 **F8** 或标题屏幕、暂停菜单中的「选项」打开面板，调整 HUD 布局、文字、主菜单和游戏辅助功能。升级后沿用已有按键和收藏。

![Hyperion 0.2.0-beta.6 · Minecraft 26.4 英文 HUD 面板](docs/hud-settings.png)

## 快速开始

退出游戏，将 **一份 Hyperion JAR** 和与游戏版本匹配的 Fabric API 放进客户端的 `mods` 目录。服务器无需安装。升级可保留偏好和按键。

从当前分支构建时，使用 `build/libs/` 中的通用包，Fabric Loader 会自动选择对应实现。不要同时安装分版包。下表列出的是已发布的 beta.6 原始分版包。

### 下载与兼容性

**[0.2.0-beta.6 预发布版](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/tag/v0.2.0-beta.6)** 覆盖 26 个游戏版本，共 23 份 JAR。1.20 和 1.21 系列按完整版本号选择。26.1 系列共用 mc26.1，26.4 系列共用 mc26.4。

| Minecraft | 点击版本号下载 JAR | Java | 最低 Fabric Loader |
| --- | --- | --- | --- |
| 26.4、26.4.1 | [26.4](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc26.4.jar) | 25 | 0.19.5 |
| 26.3、26.2 | [26.3](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc26.3.jar) · [26.2](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc26.2.jar) | 25 | 0.19.5 |
| 26.1、26.1.1、26.1.2 | [26.1](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc26.1.jar) | 25 | 0.19.5 |
| 1.21.6 至 1.21.11 | [1.21.11](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.11.jar) · [1.21.10](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.10.jar) · [1.21.9](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.9.jar) · [1.21.8](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.8.jar) · [1.21.7](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.7.jar) · [1.21.6](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.6.jar) | 21 | 0.19.3 |
| 1.21 至 1.21.5 | [1.21.5](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.5.jar) · [1.21.4](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.4.jar) · [1.21.3](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.3.jar) · [1.21.2](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.2.jar) · [1.21.1](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.1.jar) · [1.21](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.21.jar) | 21 | 0.19.3 |
| 1.20.5、1.20.6 | [1.20.6](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.6.jar) · [1.20.5](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.5.jar) | 21 | 0.19.3 |
| 1.20 至 1.20.4 | [1.20.4](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.4.jar) · [1.20.3](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.3.jar) · [1.20.2](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.2.jar) · [1.20.1](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.1.jar) · [1.20](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/hyperion-0.2.0-beta.6%2Bmc1.20.jar) | 17 | 0.19.3 |

表中最低 Loader 版本仅指 Hyperion 自身的声明。安装时还要满足 Fabric API 的要求。例如 26.4 和 26.4.1 对应的 Fabric API 0.169.4 和 0.170.1 都需要 Loader 0.20.0 或更新版本。

[实测 Fabric API 和 Loader 版本](docs/Compatibility.md) · [SHA-256 校验值](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.6/SHA256SUMS.txt) · [从源码构建](#从源码构建)

所有版本都能拖动 Hyperion 组件和用四角手柄缩放。**1.21.6 及以上**支持编辑 Fabric 注册的 HUD 图层，并在组件暂时隐藏时显示最近一次采集的预览。1.20 至 1.21.5 没有这套图层接口，隐私截图会临时隐藏整个 HUD。

1.20 至 1.20.4 保留 Modern Text Engine 排版，由 Java 绘制字形，缺少原生 FreeType 微调和 SDF。1.20 和 1.21 系列另装 Modern UI 时，由它管理全局文字，Hyperion 自行绘制面板。VoxLumen 侧栏仅在 26.4.x 提供。

## 界面预览

下图来自英文版游戏内的 **Edit layout** 和 **Tooltips**，点击可查看原图。

| 拖动 HUD、对齐网格并预览提醒 | 调整工具提示的圆角、阴影和标题 |
| --- | --- |
| [![HUD 布局编辑器](docs/hud-layout.png)](docs/hud-layout.png) | [![工具提示实时预览](docs/tooltips.png)](docs/tooltips.png) |

## 功能速览

| 功能 | 在哪里打开 | 可以做什么 |
| --- | --- | --- |
| [VoxLumen 侧栏](hyperion/README.md#voxlumen-侧栏) · 仅 26.4.x | 模组设置 → VoxLumen 光线追踪 | 在屏幕侧边管理运行库、导入或导出配置，用渐变滑块调色 |
| [HUD 与 Jade 外观](hyperion/README.md#常驻信息框与-jade) | 屏幕信息 → 样式 | 调整底色、圆角、边框、透明度和阴影。Jade 可以独立设置或跟随 HUD |
| [帧率拓展](hyperion/README.md#设置速查) | 屏幕信息 → 基础 | 在 FPS 下方查看最近 60 秒的平均帧率、1% Low 和 0.1% Low |
| [标题屏幕背景音乐](hyperion/README.md#标题屏幕背景音乐) | 界面外观 → 布局 | 选择游戏曲目或拖入本地音乐，调整播放间隔 |
| [截图隐私](hyperion/README.md#提醒与隐私) | 屏幕信息 → 基础 | 启用「隐私模式」和「仅在截图时隐藏」，平时仍能看到 HUD |

### 建议安装 FFmpeg

> [!IMPORTANT]
> **主菜单视频背景**和 MP3、M4A、FLAC、WAV、MP4 等格式的**标题屏幕音乐**需要单独安装 [FFmpeg](https://ffmpeg.org/download.html)。请把它安装在系统中。Hyperion 不会自动下载 FFmpeg。
>
> 没有 FFmpeg 也能使用图片背景和 OGG Vorbis 音乐。无法播放的曲目会变灰并自动跳过。

Windows 可用以下命令安装，完成后请**重新启动启动器**。

```powershell
winget install --id Gyan.FFmpeg.Essentials -e
```

运行 `ffmpeg -version` 能看到版本号即表示安装成功。使用便携版或自定义位置时，请参阅[指定 FFmpeg 路径](hyperion/README.md#ffmpeg)。

## 功能入口

| 入口 | 功能 |
| --- | --- |
| 我的收藏 | 收藏设置、搜索选项、编辑快捷键和快捷轮盘 |
| 屏幕信息 | 帧率、状态效果、耐久提醒、昼夜时间、HUD 布局与隐私模式 |
| 游戏辅助 | 0–1500% 伽马、镜头稳定、生命与氧气提醒、传送门换算、低耐久停挖、丢弃确认与背包统计 |
| 界面外观 | 字体、工具提示、液态玻璃、背景、主菜单、标题屏幕音乐和地图样式 |
| 音乐岛 | 播放状态、封面、同步歌词、进度与偏移 |

**VoxLumen** 需要另行安装。侧栏默认靠左，点击标题栏的停靠按钮可换到右侧。按住 **P** 查看画面，按 **Esc** 取消预览。导入只更新草稿，选「应用」后才会保存。默认预设目录为 `config/voxlumen/presets/`。运行库与导入导出按钮需要 VoxLumen 提供对应接口。

可选联动还包括 Xaero’s Minimap、Xaero’s World Map、JEI、Jade 和 Super Resolution。请按需另行安装。Hyperion 不捆绑其他模组，也不改动它们的 JAR。

[完整设置与兼容性说明](hyperion/README.md)

## 从源码构建

在仓库根目录用 **JDK 25** 运行 Gradle Wrapper。首次构建需要联网下载 Minecraft、Fabric 和构建依赖，无需本地游戏实例。

```powershell
.\gradlew.bat build
```

Linux 和 macOS 使用 `./gradlew build`。默认生成一份 `build/libs/hyperion-<版本>.jar`，包含 23 个实现，覆盖上表 26 个游戏版本。构建会检查翻译、重映射后的类和 Mixin 配置，并用 Fabric Loader 验证每个版本的选包结果。

单版本开发可运行 `./gradlew -Pmc=1.21.11 build` 或 `./gradlew -Pmc=26.4 runClient`。限制目标时只生成分版产物，不会覆盖已有的通用包。版本矩阵、源码条件与新增目标见[开发指南](hyperion/README.md#构建)。

## 隐私

Hyperion 偏好写入本机 `config/hyperion.properties`。在线歌词默认关闭。开启后，播放器和本地都没有匹配歌词时，Hyperion 会向 LRCLIB 发送曲名和歌手，时长仅用于本地比对。持续开启隐私模式会停用该请求。「仅在截图时隐藏」不会停用在线匹配，详见[网络与隐私](hyperion/README.md#网络与隐私)。

## 许可

Hyperion 自有代码采用 [GNU Lesser General Public License v3.0](LICENSE)（SPDX 标识为 `LGPL-3.0-only`）。可同时查阅 [GNU GPL v3 全文](src/main/resources/META-INF/licenses/modern-text-engine/GPL-3.0.txt)。第三方组件保留各自的授权条款。

- [Modern UI 与 Modern Text Engine 来源、修改说明及 LGPL 许可](src/main/resources/META-INF/licenses/modern-text-engine/NOTICE.txt)
- [Hyperion Sans 字体子集的 OFL 许可](src/main/resources/assets/hyperion/ui/OFL.txt)
- [Lucide 图标许可](src/main/resources/assets/hyperion/ui/LICENCE-Lucide.txt)

本项目是独立的客户端模组，与上述项目及 Minecraft 官方没有隶属关系。
