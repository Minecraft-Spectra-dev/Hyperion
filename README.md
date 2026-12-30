# Hyperion

> [!note]
>
> Last Modified in [`65858c5`](https://github.com/Minecraft-Spectra-dev/Hyperion/commit/65858c527a5d6f7fe3026573670fd9ae65d84e50)

![Hyperion · Minecraft 界面自定义模组](docs/Hyperion-06-Landscape.png)

[![Hyperion 0.2.0-beta.5](https://img.shields.io/badge/Hyperion-0.2.0--beta.5-4576D8?style=flat&labelColor=273346)](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/tag/v0.2.0-beta.5)
![Minecraft 26.3 和 26.4.x](https://img.shields.io/badge/Minecraft-26.3%20%7C%2026.4.x-36865D?style=flat&labelColor=273346)
![Fabric](https://img.shields.io/badge/Loader-Fabric-B49259?style=flat&labelColor=273346)
[![LGPL 3.0](https://img.shields.io/badge/License-LGPL--3.0-7662B5?style=flat&labelColor=273346)](LICENSE)

[English](README.en.md)

**交流群** 1077956280 · [版本记录](https://github.com/Minecraft-Spectra-dev/Hyperion/releases) · [反馈问题](https://github.com/Minecraft-Spectra-dev/Hyperion/issues)

Hyperion 是一款 Fabric 客户端模组。用 **F8** 或标题屏幕、暂停菜单中的「选项」打开面板，调整 HUD 布局、文字、主菜单和游戏辅助功能。升级后沿用已有按键和收藏。

## 快速开始

需要 Java 25、Fabric Loader 0.19.5 或更高版本，以及对应游戏版本的 Fabric API。退出游戏，把下表中匹配的**一份 JAR** 放进客户端实例的 `mods` 目录，停用旧版 Hyperion。服务器无需安装。

| Minecraft | 下载 | Fabric API 版本参考 |
| --- | --- | --- |
| 26.4.x | [Hyperion beta.5 · mc26.4](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.5/hyperion-0.2.0-beta.5%2Bmc26.4.jar) | 26.4 用 0.169.4，26.4.1 用 0.170.1 |
| 26.3 | [Hyperion beta.5 · mc26.3](https://github.com/Minecraft-Spectra-dev/Hyperion/releases/download/v0.2.0-beta.5/hyperion-0.2.0-beta.5%2Bmc26.3.jar) | 0.166.2 |

## beta.5 新功能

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

## 隐私

Hyperion 偏好写入本机 `config/hyperion.properties`。在线歌词默认关闭。开启后，播放器和本地都没有匹配歌词时，Hyperion 会向 LRCLIB 发送曲名和歌手，时长仅用于本地比对。持续开启隐私模式会停用该请求。「仅在截图时隐藏」不会停用在线匹配，详见[网络与隐私](hyperion/README.md#网络与隐私)。

## 许可

Hyperion 自有代码采用 [GNU Lesser General Public License v3.0](LICENSE)（SPDX 标识为 `LGPL-3.0-only`）。可同时查阅 [GNU GPL v3 全文](hyperion/src/main/resources/META-INF/licenses/modern-text-engine/GPL-3.0.txt)。第三方组件保留各自的授权条款。

- [Modern UI 与 Modern Text Engine 来源、修改说明及 LGPL 许可](hyperion/src/main/resources/META-INF/licenses/modern-text-engine/NOTICE.txt)
- [Hyperion Sans 字体子集的 OFL 许可](hyperion/src/main/resources/assets/hyperion/ui/OFL.txt)
- [Lucide 图标许可](hyperion/src/main/resources/assets/hyperion/ui/LICENCE-Lucide.txt)

本项目是独立的客户端模组，与上述项目及 Minecraft 官方没有隶属关系。
