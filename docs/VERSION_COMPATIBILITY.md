# 版本兼容与构建

Lorian’s Arch Orbit v1.3.2 为 Minecraft 26.2、26.3、26.4.1 分别提供 Fabric 和 NeoForge 发行包。请按游戏版本和加载器选择对应文件。三个分支独立构建，均使用 Java 25、Gradle 9.5.1 和无混淆官方命名。

## 运行依赖

以下为各分支的构建版本。允许安装的版本范围见对应分支的 [Fabric 元数据](../fabric/src/main/resources/fabric.mod.json) 和 [NeoForge 元数据](../neoforge/src/main/resources/META-INF/neoforge.mods.toml)。

| Minecraft | Fabric Loader | Fabric API | NeoForge | Architectury API |
| --- | --- | --- | --- | --- |
| 26.2 | 0.19.3 | 0.157.0+26.2 | 26.2.0.52-beta | 21.0.7 |
| 26.3 | 0.20.0 | 0.163.0+26.3 | 26.3.0.41-beta | 22.0.3 |
| 26.4.1 | 0.20.1 | 0.170.1+26.4.1 | 26.4.1.5-beta | 23.3.6 |

两种加载器都需要相应版本的 Architectury API。Fabric 还需要 Fabric API。配置界面依赖 YACL，Fabric 可安装 Mod Menu 从模组列表进入。Radial 联动仅适用于下表列出的 Fabric 版本。这些客户端可选依赖无需安装到专服。

| Minecraft | YACL | Mod Menu | Radial |
| --- | --- | --- | --- |
| 26.2 | 3.9.6 | 20.0.1 | 3.1.0+26.2 |
| 26.3 | 3.9.7 | 21.0.0 | 3.2.2+26.3 |
| 26.4.1 | 3.9.12+26.4 | 22.0.0-rc.3 | 3.3.1+26.4.1 |

在 26.2 的 NeoForge 客户端上，Architectury API 21.0.7 可能会提示其 `logoFile` 字段已弃用。若只有这条警告，可以继续进入主菜单。Arch Orbit 的三个版本均已使用 `iconFile`。

## 可选客户端联动

下表列出 Fabric 客户端的验证组合。以下 Mod 均为可选依赖，NeoForge 版和专用服务器无需安装。远景选择器独立于 YACL 配置页。

| Minecraft | [Optimized Block Entities](https://modrinth.com/mod/obe/versions) | [Bobby](https://modrinth.com/mod/bobby) | [Voxy](https://modrinth.com/mod/voxy/versions) | 双装远景时的 Sodium |
| --- | --- | --- | --- | --- |
| 26.2 | 1.1.49、1.3.0 至 1.3.2 | 5.2.15 | 0.2.19-beta | 0.9.2 |
| 26.3 | 1.2.0、1.3.0 至 1.3.2 | 5.2.17 | 0.2.21-beta | 0.9.4 |
| 26.4.1 | 1.3.5 | 5.2.18+mc26.4 | 暂无对应版本 | — |

26.4.1 沿用文件名带 `26.4` 的 YACL 和 Bobby。这两个版本的加载器元数据均允许在 26.4.1 运行。

Fabric 26.2 和 26.3 已验证 YOSBR 0.1.2 的[整合包首启选项](../CONFIGURATION.md#整合包首启选项)。该功能仅在安装 YOSBR 且提供了非空模板时运行。

OBE 1.3.2 改为一次生成整个箱子模型，旧版则逐个处理箱体、箱盖和锁扣。Arch Orbit 从 v1.3.1 起兼容这两种方式。箱子闭合时的静态模型和打开时的动态模型都沿用「连接材质修复」中的箱子开关。

26.3 的 Voxy 0.2.20-beta、0.2.21-beta 与 Iris 1.12 及以上版本互斥。Fabric 在进入主菜单前就会检查依赖，选择普通视距或 Bobby 也无法跳过此检查。安装前请核对 Voxy 对 Sodium、Iris 的版本要求。详见[远景模式](../CONFIGURATION.md#远景模式)。

## 功能差异

| Minecraft | 同类 / 同系 / 色系渐变组数 | 方块与配色 |
| --- | --- | --- |
| 26.2 | 68 / 56 / 39 | 普通床连接面修复。该版本尚无麦秆床。 |
| 26.3 | 68 / 56 / 39 | 麦秆床沿用床的修复开关，独立露出的床头、床尾均会补面。 |
| 26.4.1 | 72 / 60 / 39 | 保留麦秆床修复。26.4 新增的 25 个方块均加入三种内置预设和全部本地候选，冰晶和冰锥支持交叉平面取色。 |

三个分支均可按 `V` 切换屏障、光源方块与结构空位的显示，各类方块可单独选择。自定义色轮分组继续优先于同 ID 的内置分组。[恢复默认分组](PALETTE_GUIDE.md)会同时重置一级和二级分组，建议先导出备份。

## 配置与数据兼容

| 类型 | v1.3.2 的读写规则 |
| --- | --- |
| 配置 | 当前 schema 为 3。缺少 `show_structure_voids` 时默认选中结构空位，仍沿用原有显示总开关。 |
| 交互距离 | 协议版本为 1。服务端未安装、未授权或协议不匹配时，客户端保持原版距离。 |
| 色轮分享 | 分享格式为 1。跨游戏版本导入时还需核对物品 ID 和组件是否存在。 |
| 渐变方案与候选集合 | 导出格式为 2，可读取格式 1 和 2。旧方案的 `build` 识别为“建筑友好方块”。 |

各版本可用的物品和模型不同。切换版本前请备份配置，在副本上验证导入。详见[配置与故障排查](../CONFIGURATION.md)和[本地配色与纹理匹配](HUEBLOCKS.md)。

## 构建发行包

在目标版本的仓库根目录执行，先用 `--version` 确认 Gradle 使用 JDK 25。

```powershell
.\gradlew.bat --version
.\gradlew.bat build
```

在 macOS 或 Linux 上使用 `./gradlew build`。`build` 包含公共模块单元测试和两个加载器的构建。发行包路径如下，安装时只选其中一个，跳过 `-dev.jar` 和 `-sources.jar`。

- `fabric/build/libs/lorian-arch-orbit-fabric-1.3.2+<游戏版本>.jar`
- `neoforge/build/libs/lorian-arch-orbit-neoforge-1.3.2+<游戏版本>.jar`

需要验证资源生成时单独运行 `.\gradlew.bat :fabric:runDatagen`。在 26.4 系列中，将它和 `:fabric:runServer` 放进同一次 Gradle 调用会触发 `fabric/run/resources` 的任务依赖检查。

开发环境可分别运行 `:fabric:runClient`、`:neoforge:runClient`、`:fabric:runServer` 和 `:neoforge:runServer`。自动化检查见[编辑器交互测试](../scripts/interaction-smoke/README.md)和[资源重载测试](../scripts/local-colors-smoke/README.md)。

## 维护不同版本的接口

| 分支 | Loom / Architectury Plugin | 移植时需注意 |
| --- | --- | --- |
| 26.2 | 1.17-SNAPSHOT / 3.5-SNAPSHOT | 破坏效果注入点为 `addBreakingBlockEffect`。Radial 编辑器使用 3.1 接口。 |
| 26.3 | 1.17.493 / 3.5.170 | 改用 `addBreakingParticles`，只过滤粒子并保留破坏声音。箱子连接补面和破坏覆盖层分别提交。Radial 编辑器改用 3.2 接口。 |
| 26.4.1 | 1.17.495 / 3.5.170 | `GuiGraphicsExtractor` 提供鼠标坐标和帧时间，控件与延迟绘制的提示框共用画布变换。NeoForge 图标字段使用 `iconFile`。Fabric 使用 Radial 3.3 的槽位编辑器，在客户端每刻开始时处理共用按键。 |

26.4.1 沿用 26.4 的工程和工具链。两个版本的方块状态、物品定义和方块模型相同，原有预设与自定义分组无需迁移。

当前分支的实际依赖以 [gradle.properties](../gradle.properties) 和 [build.gradle](../build.gradle) 为准。新增目标版本时参照[向上迁移指南](UPWARD_MIGRATION.md)或[向下迁移指南](DOWNWARD_MIGRATION.md)。
