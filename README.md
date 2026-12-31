# Hyperion

> [!note]
>
> Last Modified in [`70a0785`](https://github.com/Minecraft-Spectra-dev/Hyperion/commit/70a07855cf8a57fd15c5185bcd14a1adf09863ee)

[![Hyperion 0.2.0-beta.6](https://img.shields.io/badge/Hyperion-0.2.0--beta.6-4576D8?style=flat&labelColor=273346)](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/tag/v0.2.0-beta.6)
![Minecraft 1.20 至 1.21.11、26.1 至 26.4.x](https://img.shields.io/badge/Minecraft-1.20--1.21.11%20%7C%2026.1--26.4.x-36865D?style=flat&labelColor=273346)
![Fabric](https://img.shields.io/badge/Loader-Fabric-B49259?style=flat&labelColor=273346)
[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-7662B5?style=flat&labelColor=273346)](LICENSE)

**交流群** 1077956280 · [版本记录](https://github.com/Minecraft-Spectra-dev/Hyperion/releases) · [反馈问题](https://github.com/Minecraft-Spectra-dev/Hyperion/issues)

Hyperion 是一款 Fabric 客户端模组。用 **F8** 或标题屏幕、暂停菜单中的「选项」打开面板，调整 HUD 布局、文字、主菜单和游戏辅助功能。升级后沿用已有按键和收藏。

![Hyperion 0.2.0-beta.6 · Minecraft 26.4 英文 HUD 面板](docs/hud-settings.png)

## 快速开始

退出游戏，在对应客户端的 `mods` 目录只启用**一份**与 Minecraft 版本匹配的 Hyperion，并安装对应版本的 Fabric API。服务器无需安装。升级可保留偏好和按键。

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

在 Windows 上使用 PowerShell 7 和 JDK 25。构建脚本从已启动过的 Fabric 实例读取游戏、Loader 和 Fabric API，按实例版本选择源码。实例位于 `.minecraft/versions/` 下，依赖位于 `.minecraft/libraries/`。支持 PCL 合并式实例和继承原版的实例，后者需要保留对应的原版目录。

在仓库根目录打开 PowerShell。将下方示例路径替换为自己的安装目录。已经设置好 `JAVA_HOME` 时可跳过第二行。

```powershell
$env:HYPERION_INSTANCE = 'D:\Games\.minecraft\versions\26.3-Fabric-0.20.1'
$env:JAVA_HOME = 'D:\Java\jdk-25'
./hyperion/build.ps1
```

生成的模组位于 `hyperion/build/`。也可以直接向构建脚本传入 `-Instance` 和 `-Jdk`。测试构建可用 `-Version` 指定版本号，它会同时写入文件名和模组元数据。构建时会检查五份语言资源的键和占位符。

所有目标使用 JDK 25 构建，脚本按上表生成对应版本的 Java 字节码。构建 1.20、1.21 系列时，脚本会校验并缓存 Mojang 客户端映射及映射工具，使用 Fabric 实例已有的 intermediary 映射。详见[构建说明](hyperion/README.md#构建)。

## 隐私

Hyperion 偏好写入本机 `config/hyperion.properties`。在线歌词默认关闭。开启后，播放器和本地都没有匹配歌词时，Hyperion 会向 LRCLIB 发送曲名和歌手，时长仅用于本地比对。持续开启隐私模式会停用该请求。「仅在截图时隐藏」不会停用在线匹配，详见[网络与隐私](hyperion/README.md#网络与隐私)。

## 许可

Hyperion 自有代码采用 [GNU Lesser General Public License v3.0](LICENSE)（SPDX 标识为 `LGPL-3.0-only`）。可同时查阅 [GNU GPL v3 全文](hyperion/src/main/resources/META-INF/licenses/modern-text-engine/GPL-3.0.txt)。第三方组件保留各自的授权条款。

- [Modern UI 与 Modern Text Engine 来源、修改说明及 LGPL 许可](hyperion/src/main/resources/META-INF/licenses/modern-text-engine/NOTICE.txt)
- [Hyperion Sans 字体子集的 OFL 许可](hyperion/src/main/resources/assets/hyperion/ui/OFL.txt)
- [Lucide 图标许可](hyperion/src/main/resources/assets/hyperion/ui/LICENCE-Lucide.txt)

本项目是独立的客户端模组，与上述项目及 Minecraft 官方没有隶属关系。
