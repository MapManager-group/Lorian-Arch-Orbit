# Lorian’s Arch Orbit

> [!NOTE]
> This is a project by AI. If you mind this, please do not use this mod.

中文 · [English](README_en.md)

| 新 Logo | 旧 Logo |
| :---: | :---: |
| ![Lorian’s Arch Orbit 新 Logo](./docs/image/icon.png) | ![Lorian’s Arch Orbit 旧 Logo](./docs/image/icon-old.png) |

面向创造模式建筑师、地图作者和整合包团队的建筑辅助 Mod。支持 Minecraft 26.2、26.3 和 26.4.1 的 Fabric 与 NeoForge 版本，主要功能均可独立开关并热重载。

## 安装与版本

v1.3.2 支持以下三个 Minecraft 版本，均使用 Java 25。请按游戏版本和加载器选择对应的 JAR，放进游戏实例的 `mods` 目录。

| Minecraft | 加载器 | Radial 联动 |
| --- | --- | --- |
| 26.2 | Fabric、NeoForge | 仅 Fabric |
| 26.3 | Fabric、NeoForge | 仅 Fabric |
| 26.4.1 | Fabric、NeoForge | 仅 Fabric |

- **Fabric** 需要 [Fabric API](https://modrinth.com/mod/fabric-api) 和 [Architectury API](https://modrinth.com/mod/architectury-api)。
- **NeoForge** 需要 [Architectury API](https://modrinth.com/mod/architectury-api)。
- **配置界面** 需要 [YetAnotherConfigLib (YACL)](https://modrinth.com/mod/yacl)。Fabric 还可以安装 [Mod Menu](https://modrinth.com/mod/modmenu)，从模组列表进入配置。

只安装在客户端就能使用色轮、渐变配色、智能选取和显示修复。要修改交互距离，服务端也需要安装本 Mod 和相应依赖，并开启授权。

## 基本功能

默认按 `P` 打开编辑器，按 `O` 打开配置。按键可在 Minecraft 的控制设置中修改。

### 物品色轮

在创造模式下手持红色混凝土，按住 `R`，滚动鼠标滚轮切换材料，松开按键即可继续建造。滚动会直接替换当前快捷栏槽位的物品。

| 色轮 | 默认按法 | 新配置下的用途 |
| --- | --- | --- |
| 一级 | 按住 `R` | 按“色系渐变”选相近颜色的材料 |
| 二级 | 快速按两次 `R`，第二次按住 | 按“同系方块”切换同一系列的材料 |
| 临时 | 快速按三次 `R`，第三次按住 | 使用渐变配色器中已应用的结果 |

一级和二级都可以改用“同类方块”，例如在不同材料的楼梯之间切换。26.4 新增的 25 个方块都已加入三种预设。你还可以自己分组、调整顺序，通过分享码或 JSON 把分组发给其他人。

Fabric 客户端可选装 [Radial](https://modrinth.com/mod/radial)。色轮与 Radial 共用按键时，主手有物品就由已启用的色轮响应，即使物品没有匹配的分组。主手为空时按键交给 Radial。想空手打开临时色轮，可以给它单独绑定一个键。

[色轮使用教程](docs/PALETTE_GUIDE.md)

![手持红色混凝土打开一级色轮](./docs/image/物品色轮示意.png)

### 渐变配色

按 `P` 进入 **渐变配色器**。选取两种或更多颜色作为节点，也可以直接从方块的指定面取色。生成后可以替换并锁定某一格，平铺查看纹理，或对比前后两次结果。

配色器在本地读取游戏资源和已启用的资源包，无需联网。结果可以应用到临时色轮、物品栏或永久色轮分组。想下次继续调整，可单独导出渐变参数和候选集合。

[渐变配色教程](docs/GRADIENT_GUIDE.md)

![渐变配色器中的颜色节点](./docs/image/颜色节点示例.png)

### 智能中键选取

在创造模式下对准方块，短按中键仍按原版方式选取。按住约 100 毫秒，周围有至少两种候选时会出现轮盘。滚动选择，松开中键确认。

默认的**上下文模式**会参考周围材料和最近的选择。也可以在配置中改用**相邻模式**或**范围模式**。

![从周围方块中选取材料](./docs/image/智能中键候选轮盘.png)

### 交互距离修改

此功能在客户端和服务端默认都关闭。按[服务端配置](CONFIGURATION.md#服务端配置)启用后，在创造模式下按住 `G` 并滚动，每次调整 1 格。同时按住潜行键时每次调整 8 格。可调范围为 5–128 格，实际距离受服务端上限约束。

![调整方块交互距离](./docs/image/交互距离修改.png)

### 连接材质修复

当建筑中只保留床头、半扇门或半个双箱时，Mod 会补齐露出的连接面。26.3 起，单独保留的麦秆床头和床尾都会按麦秆底座的高度补面。

还支持标准墙、玻璃板、伸出的活塞、地狱传送门的四个边缘面和末地传送门的五个非顶面。每类修复都能独立开关，只改变显示效果。

![连接材质修复示例，图中的麦秆床从 Minecraft 26.3 起提供](./docs/image/连接材质修复示例.png)

### 不可见方块显示

按 `V` 显示或隐藏屏障、光源方块和结构空位。按 `O` 打开配置，在“行为”中选择要显示的类型。结构空位（`minecraft:structure_void`）使用原版图标和品红色半透明背景，选取范围和碰撞规则保持原样。

![屏障、光源方块和结构空位的显示效果](./docs/image/不可见方块显示.png)

### 远景模式

在 Fabric 客户端安装 [Bobby](https://modrinth.com/mod/bobby) 或 [Voxy](https://modrinth.com/mod/voxy) 后，点击主菜单或暂停菜单按钮组旁的**望远镜**。选中的模式会以黄色粗体和中括号标出，点击「应用」保存。两个 Mod 可以同装，未安装的选项会变灰。这个页面无需 YACL 或 Mod Menu。

| 主菜单入口 | 远景模式选择 |
| :---: | :---: |
| ![「多人游戏」按钮右侧的望远镜](./docs/image/远景模式入口.png) | ![当前使用 Bobby，准备切换到 Voxy](./docs/image/远景模式选择.png) |

- **普通视距** 关闭两种远景功能，保留已有缓存。
- **Bobby 完整区块** 在客户端视距内，显示服务器视距外曾经走访过的完整区块。适合查看远处建筑的细节。
- **Voxy 远景** 采集走访过的区块，用简化模型显示大范围的地形和建筑。

在主菜单应用后，直接进入世界即可。只有需要重启客户端时，页面才会显示「退出游戏」。在世界内应用后，可以用底部按钮保存并退出世界或断开连接，重进后新模式生效。

首次使用时，如果两种远景同时开启，或 Voxy 的三个开关只开启了部分，Mod 会自动切回普通视距。26.4.1 目前仅支持 Bobby。详见[远景配置与生效时机](CONFIGURATION.md#远景模式)。

## 文档

- [色轮使用教程](docs/PALETTE_GUIDE.md) · [Color Wheel Guide](docs/PALETTE_GUIDE_en.md)
- [渐变配色教程](docs/GRADIENT_GUIDE.md) · [Gradient Guide](docs/GRADIENT_GUIDE_en.md)
- [配置文件与故障排查](CONFIGURATION.md) · [版本兼容性](docs/VERSION_COMPATIBILITY.md) · [更新记录](UPDATE_NOTES.md)
- [项目设计](DESIGN.md) · [本地配色与候选预设](docs/HUEBLOCKS.md)
- [向上迁移指南](docs/UPWARD_MIGRATION.md) · [向下迁移指南](docs/DOWNWARD_MIGRATION.md)

## TODO

1. 编辑器 GUI 优化

## 鸣谢

- [LotTweaks](https://github.com/aruma256/LotTweaks) 提供了色轮、智能选取和交互距离的行为参考。
- [Visible Barriers](https://github.com/AmyMialeeMods/visiblebarriers) 提供了不可见方块显示的行为参考。
- [HueBlocks](https://github.com/1280px/hueblocks) 提供了渐变配色的设计参考和早期候选预设。
- 可爱的酒狐。

## 协议

[MIT License](LICENSE)
