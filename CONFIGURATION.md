# 配置文件与故障排查

[返回 README](README.md) · [色轮使用教程](docs/PALETTE_GUIDE.md) · [渐变配色教程](docs/GRADIENT_GUIDE.md) · [版本兼容性](docs/VERSION_COMPATIBILITY.md)

安装 YACL 后，按 `O` 打开客户端配置。**功能**页控制各功能的总开关，**行为**页调整预设、按键响应和显示方式，**界面**页控制 HUD。默认按 `P` 编辑色轮分组和渐变。修改快捷键请打开 Minecraft 的控制设置。

只想开启交互距离时，直接看[服务端配置](#服务端配置)。其他常见问题见[故障排查](#故障排查)。

## 文件

在当前游戏实例或服务端目录下打开 `config/lorian_arch_orbit/`。若启动器为每个版本单独建了目录，请进入正在运行的那个实例。

| 文件或目录 | 用途 |
| --- | --- |
| `client.json` | 客户端功能开关、行为和 HUD |
| `distance_mode.json` | 远景模式首次初始化标记与待生效的选择。仅在有可用远景联动时创建 |
| `first_launch_options.done` | Fabric 26.2、26.3 的 YOSBR 首启检查标记。保留此文件可防止重复应用默认选项 |
| `server.json` | 服务端的交互距离授权，单人游戏也使用这份配置 |
| `lorian_arch_orbit-wheel-primary.json` | 一级色轮中新增或修改过的分组 |
| `lorian_arch_orbit-wheel-secondary.json` | 二级色轮中新增或修改过的分组 |
| `palette-shares/` | 导出和导入色轮分享包 |
| `gradient-plans/` | 手动导出的渐变参数和候选集合 |
| `local-colors/<游戏版本>.json` | 可重新计算的本地纹理颜色缓存 |

Mod 会在首次加载时创建所需的配置文件。用文本编辑器保存后，Mod 会等待约 250 毫秒再读取更改。客户端也可执行 `/lorian_arch_orbit reload`，它只重载客户端配置和两层色轮文件。

下文用点号表示 JSON 的嵌套层级。例如 `features.invisible_blocks.show_structure_voids` 是 `features` 对象中 `invisible_blocks` 下的 `show_structure_voids` 字段。

## 整合包首启选项

适用于安装了 YOSBR 的 Fabric 26.2 和 26.3 客户端。整合包作者只需分发 `config/yosbr/options.txt`。请勿随包分发实例根目录的 `options.txt` 或 `config/lorian_arch_orbit/first_launch_options.done`，以免覆盖玩家设置或跳过首启检查。

根目录没有 `options.txt` 时，YOSBR 会按原流程复制模板。若启动器提前创建了空文件，或只写入了 `lang` 和 `forceUnicodeFont` 中的一项或两项，Arch Orbit 会在游戏读取选项前保留这些值，并从模板补齐亮度、快捷键、资源包列表等缺失项。资源包按模板顺序加载。

模板缺失或为空时不会补写。根文件含有其他字段、重复键或格式错误时，Arch Orbit 会保留原文件。首启检查完成后，更新 Mod 或模板不会重新套用默认值。已经启动过的实例如果缺少预设，请在游戏中调整对应选项。

## 客户端配置

在 `client.json` 中，每个功能都有独立的 `enabled` 开关。除交互距离扩展外，其他功能默认启用。`ui.hud_enabled` 默认为 `true`，允许显示 HUD。

### 不可见方块显示

按 `V` 显示或隐藏选中的类型。在 **行为** 页取消勾选不需要的类型。例如只想看结构空位，就只保留 **显示结构空位**。

| `features.invisible_blocks` 下的字段 | 默认值 | 作用 |
| --- | --- | --- |
| `enabled` | `true` | 允许切换显示 |
| `currently_visible` | `false` | 记录上次切换后的显示状态 |
| `show_barriers` | `true` | 显示屏障 |
| `show_light_blocks` | `true` | 显示光源方块 |
| `show_structure_voids` | `true` | 显示结构空位，旧配置缺少此项时也会选中 |

三个类型开关只决定按下 `V` 后显示哪些方块。结构空位的品红色标记不改变碰撞或选取范围。

### 色轮

| `features.palette_wheel` 下的字段 | 默认值 | 可用值及含义 |
| --- | --- | --- |
| `primary_default_preset` | `color_categories` | 一级预设，默认“色系渐变” |
| `secondary_default_preset` | `item_tag_b` | 二级预设，默认“同系方块” |
| `animation` | `expand` | `expand` 同时展开，`clockwise` 顺时针依次显现，`off` 关闭动画 |
| `rotation_direction` | `clockwise` | 滚轮向上时，`clockwise` 顺时针，`counterclockwise` 逆时针 |
| `target_position` | `bottom` | 选中物品的位置，可选 `bottom`、`top`、`left`、`right` |
| `arrow_style` | `vanilla` | `vanilla` 原版，`arrow` 箭头，`pointer` 指针，`none` 无 |

两层都能选 `item_tag_a`（同类方块）、`item_tag_b`（同系方块）或 `color_categories`（色系渐变）。默认预设决定内置分组，色轮文件的 `groups` 只保存自定义内容。修改过的内置组按 ID 覆盖默认成员。要恢复单个内置组，在编辑器中选中它，点击 **操作 → 删除**，检查恢复后的成员，再点击 **保存**。

旋转方向、目标位置和箭头样式同时用于一级、二级、临时色轮和编辑器预览。改变旋转方向不会重排分组或改变智能中键轮盘的行为。旧配置中的箭头样式 `shift` 会迁移为 `arrow`。

### 智能选取

在创造模式下，对准方块，按住原版“选取方块”键。默认是鼠标中键。附近至少有两种可选物品时才会出现轮盘。

| `features.smart_pick` 下的字段 | 默认值 | 作用 |
| --- | --- | --- |
| `mode` | `context` | `adjacent` 相邻、`range` 范围、`context` 上下文 |
| `scan_radius` | `3` | 以目标方块为中心的扫描半径，1–3 格 |
| `candidate_limit` | `12` | 上下文模式最多显示 8–24 个候选 |
| `hold_threshold_ms` | `100` | 触发长按的等待时间，50–1000 毫秒 |
| `history_weight` | `true` | 上下文模式优先考虑最近选过的材料 |
| `debug_stats` | `false` | 在日志中记录扫描数量和耗时 |

### 连接材质修复

在 `features.connected_texture_fix` 下选择要修复的类型。以下各项默认开启，修改开关会触发资源重载，等加载完成后再检查效果。

| 字段 | 修复内容 |
| --- | --- |
| `walls` | 标准墙体的墙臂内端面 |
| `beds` | 床头和床尾露出的连接面，26.3 起也包括麦秆床 |
| `doors` | 门上下两半的连接面 |
| `glass_panes` | 上下玻璃板轮廓不同时露出的水平面 |
| `chests` | 双箱只剩一半时露出的连接面 |
| `pistons` | 普通活塞和粘性活塞伸出时底座与活塞头的连接面 |
| `nether_portals` | 地狱传送门的四个窄边缘面 |
| `end_portals` | 末地传送门的底面和四个侧面 |

旧版的 `portals` 值会用作两个传送门开关缺失时的默认值。

### 箱子连接面与渲染优化

箱子修复适用于仍保留 `left` 或 `right` 双箱状态的半个箱子。安装 Optimized Block Entities（OBE）时，关闭的箱子可能使用静态模型，打开时切回动态渲染。若只有打开时能看到补面，先确认总开关与 `chests` 都已启用，再检查 OBE 和资源包组合。修复只影响模型，不会改变箱内物品。

## 远景模式

在 Fabric 客户端安装 [Bobby](https://modrinth.com/mod/bobby) 或 [Voxy](https://modrinth.com/mod/voxy) 后，主菜单和暂停菜单的按钮组旁会出现望远镜。两者可以同装。请先核对[游戏版本及渲染依赖](docs/VERSION_COMPATIBILITY.md#可选客户端联动)。

1. 点击望远镜。它通常在主菜单「多人游戏」一行的右侧，暂停时则在「选项」一行的右侧。其他 Mod 占用该位置时，望远镜会移到按钮组旁的空位。
2. 绿色文字显示当前模式。选中的模式用黄色粗体和中括号标出，如 **[ Voxy 远景 ]**。点击「应用」保存。
3. 在主菜单应用后，直接进入世界即可。只有页面提示需要重启时，底部才会显示「退出游戏」。此时关闭客户端后再启动。
4. 在世界内应用后，当前模式保持不变，新模式显示在「待生效」一栏。可以点击「取消切换」，也可以用底部的按钮保存并退出单人世界或断开服务器连接。重新进入世界后，新模式生效。

| 暂停菜单入口 | 应用后断开连接 |
| :---: | :---: |
| ![暂停菜单「选项」一行右侧的望远镜](./docs/image/远景模式暂停入口.png) | ![当前使用 Bobby，断开并重连后切换至 Voxy](./docs/image/远景模式待生效.png) |

下表中 Voxy 的三项依次为总开关、渲染和采集。Arch Orbit 只改动已安装且可用的 Mod 的这些开关，保留其他选项、视距和缓存。

| 模式 | `config/bobby.conf` 的 `enabled` | `config/voxy-config.json` 的 `enabled` / `enable_rendering` / `ingest_enabled` |
| --- | --- | --- |
| 普通视距 | 关 | 关 / 关 / 关 |
| Bobby 完整区块 | 开 | 关 / 关 / 关 |
| Voxy 远景 | 关 | 开 / 开 / 开 |

首次使用时，符合上表的组合会保留。其余组合自动切换到普通视距。以后自行修改第三方开关形成其他组合时，页面显示「自定义」。选择并应用一种模式即可重新按表设置。

**看不到远处建筑时**，先在多人服务器上将客户端视距调到高于服务器视距。走到建筑附近，等区块加载后再退到服务器视距外。Bobby 默认只在多人游戏中生效，切换后需要重新连接，才能创建新的区块缓存管理器。Voxy 需要先采集区块，首次生成远景可能需要等待。

在 26.4 单装 Bobby 5.2.18 的测试中，一次传送约 200 格后偶尔会出现缓存区块未显示的情况。可以分段返回或重新连接服务器。停用 Arch Orbit 后也能复现。

若保存失败，请检查两份第三方配置的格式、写入权限和 `logs/latest.log`。修复后再应用，无需清空区块缓存。

## 配色界面尺寸

编辑器跟随窗口大小和 GUI 缩放。窗口较小时，色轮编辑器会把各栏改为页签，渐变配色器会显示 **设置** 和 **结果** 两个页签。可用滚轮或 Page Up / Page Down 浏览设置。调整窗口大小时会保留草稿和搜索内容，并取消正在进行的拖拽。

色轮上只显示部分物品时，看准星下的“当前位置 / 总数”，继续滚动即可浏览其余成员。若 Jade 等 HUD 遮挡色轮，可调整对应 Mod 的位置或缩放。

## 服务端配置

**客户端和服务端都要开启交互距离扩展。** 单人游戏请编辑当前实例的 `server.json`，多人游戏由管理员编辑服务端的同名文件。

1. 在 `server.json` 中找到 `features` 下的 `reach_extension`，把 `enabled` 改为 `true`。按需设置上限和权限。
2. 客户端按 `O`，在 **功能** 页勾选 **交互距离扩展** 并保存，或把 `client.json` 中的 `features.reach_extension.enabled` 改为 `true`。
3. 进入创造模式，按住 `G` 滚动鼠标滚轮。每次调整 1 格，同时按住潜行键每次调整 8 格。屏幕显示服务端确认的实际距离。

下面的 `server.json` 示例允许创造模式玩家把距离调到 32 格。已有其他设置时，只修改对应字段。

```json
{
  "config_version": 3,
  "features": {
    "reach_extension": {
      "enabled": true,
      "maximum_distance": 32,
      "creative_only": true,
      "required_permission_level": 0,
      "requests_per_second": 10
    }
  }
}
```

| `features.reach_extension` 下的服务端字段 | 默认值 | 作用 |
| --- | --- | --- |
| `enabled` | `false` | 允许客户端请求调整距离 |
| `maximum_distance` | `128` | 服务端上限，5–128 格 |
| `creative_only` | `true` | 仅允许创造模式玩家请求。客户端的 `G` 键只在创造模式下生效 |
| `required_permission_level` | `0` | 最低权限等级，0–4 |
| `requests_per_second` | `10` | 每名玩家每秒最多请求 1–40 次 |

客户端 `features.reach_extension.distance` 保存请求距离，默认 5 格，范围 5–128 格。服务端未安装本 Mod、未授权或协议不兼容时，保留原版交互距离。未安装本 Mod 的玩家也可以加入服务器。

## 渐变配色数据

启动客户端或重新加载资源包时，配色器会在本地分析方块模型和纹理，复用内容未变的颜色缓存。旧版 `hueblocks/` 下载缓存已停用。更换资源包后请重新生成渐变。若某个已锁定方块不再符合筛选条件，先替换或解锁该位置。

找不到某个方块时，试试 **全部本地候选** 和 **全部朝向**，再检查手动排除的项目。将鼠标悬停在状态行可查看跳过原因。详见[本地配色与候选预设](docs/HUEBLOCKS.md)。

## 临时色轮与物品回滚

临时色轮仅保存在内存中，重启游戏后清空。使用临时色轮替换手持物品或直接应用到物品栏时，会备份每个槽位首次被覆盖前的物品、数量和组件。请在离开服务器或切换玩家前，回到渐变配色器点击 **恢复物品**。恢复会覆盖这些槽位的现有内容，并清空备份。一级、二级色轮的普通切换不记录备份。

## 编辑器工作流

按 `P` 进入编辑器。切换页面或返回首页会保留草稿。退出整个编辑器前，请在[色轮编辑器](docs/PALETTE_GUIDE.md)保存分组，或在[渐变配色器](docs/GRADIENT_GUIDE.md)导出想保留的参数。临时色轮与物品备份在关闭编辑器后仍可使用。

## 升级与兼容

- 当前配置版本为 `3`。版本 0、1、2 会自动升级，迁移前在同目录备份原文件为 `.bak`，未知字段会保留。较高版本的配置会被拒绝读取，避免覆盖。
- 当前交互距离协议为 `1`。协议不匹配时无法扩展距离。
- 色轮分享包单独记录格式版本。导入失败不会修改现有分组。
- 渐变参数与候选集合导出为格式 2，支持读取格式 1 和 2。旧方案中的 `build` 对应“建筑友好方块”。

## 故障排查

| 现象 | 建议检查 |
| --- | --- |
| 按 `O` 无法打开配置 | 确认安装了与加载器和游戏版本匹配的 YACL。Fabric 安装 Mod Menu 后也可以从模组列表进入，NeoForge 可直接从模组列表进入 |
| 修改文件后没有生效 | 检查实例目录、JSON 语法和字段层级。客户端可执行 `/lorian_arch_orbit reload`，再查看 `logs/latest.log` 中的 `lorian_arch_orbit` 警告 |
| 配置文件损坏 | Mod 会保留原文件，并继续使用上一份有效配置或内存默认值。先备份损坏文件，再修复或移走后重载。请保留已有的 `.bak` |
| 交互距离始终为 5 格 | 检查服务端安装、两端开关、游戏模式、权限和距离上限。服务端刚调整授权时，重新加入服务器再试 |
| 色轮按键没反应 | 在控制设置中搜索 `Lorian’s Arch Orbit`，检查按键冲突和[手持物品所属分组](docs/PALETTE_GUIDE.md)。Fabric 客户端若安装了 Radial，请检查[共用按键规则](docs/PALETTE_GUIDE.md#radial-共用按键与目标物品) |
| 按 `V` 后没有标记 | 确认 **功能 → 不可见方块显示** 已启用，**行为** 页选中了目标类型，且 **当前显示状态** 为开启 |
| 模型缺面或透明显示异常 | 等待资源重载结束，再分别停用自定义资源包、光影、Sodium 或 Embeddium，找出影响显示的组合 |
