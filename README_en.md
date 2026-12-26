# Lorian’s Arch Orbit

> [!NOTE]
> This is a project by AI. If you mind this, please do not use this mod.

[中文](README.md) · English

| New logo | Old logo |
| :---: | :---: |
| ![New Lorian’s Arch Orbit logo](./docs/image/icon.png) | ![Old Lorian’s Arch Orbit logo](./docs/image/icon-old.png) |

A building-assistance mod for Creative builders, map makers, and modpack teams. It supports Minecraft 26.2, 26.3, and 26.4.1 on Fabric and NeoForge. Major features can be toggled independently and hot-reloaded.

## Installation and versions

All three supported Minecraft versions use Java 25. Choose the v1.3.2 JAR that matches both your Minecraft version and loader. Place it in your game instance’s `mods` folder.

| Minecraft | Loaders | Radial integration |
| --- | --- | --- |
| 26.2 | Fabric, NeoForge | Fabric only |
| 26.3 | Fabric, NeoForge | Fabric only |
| 26.4.1 | Fabric, NeoForge | Fabric only |

- **Fabric** requires [Fabric API](https://modrinth.com/mod/fabric-api) and [Architectury API](https://modrinth.com/mod/architectury-api).
- **NeoForge** requires [Architectury API](https://modrinth.com/mod/architectury-api).
- The **configuration screen** requires [YetAnotherConfigLib (YACL)](https://modrinth.com/mod/yacl). On Fabric, [Mod Menu](https://modrinth.com/mod/modmenu) also provides a settings shortcut in the mod list.

The wheels, gradient workbench, smart pick and rendering features work with just the client installation. To adjust block reach, the server also needs the mod, its dependencies and a configuration that grants access.

## Features

Press `P` to open the editor or `O` for settings. You can change the default bindings in Minecraft’s Controls menu.

### Item color wheels

In Creative mode, select red concrete on your hotbar. Hold `R` and scroll to switch materials. Each scroll replaces the item in the selected hotbar slot. Release the key to keep building.

| Wheel | Default gesture | Default selection |
| --- | --- | --- |
| Primary | Hold `R` | **Color Gradients** groups materials by similar colors |
| Secondary | Tap `R` twice and hold the second press | **Block Families** groups related materials |
| Temporary | Tap `R` three times and hold the third press | The result you applied in the gradient workbench |

Either permanent wheel can use **Block Types** to switch between materials of the same shape, such as stairs. All three presets include the 25 new blocks in 26.4. Create and reorder your own groups, then share them by code or JSON file.

On Fabric, you can install [Radial](https://modrinth.com/mod/radial) alongside Arch Orbit. If they share a key, the enabled wheel takes priority when your main hand holds an item, even if no group matches. With an empty hand, the key opens Radial. Assign a separate key to the temporary wheel to use it empty-handed.

[Color Wheel Guide](docs/PALETTE_GUIDE_en.md)

![Opening the primary wheel with red concrete](./docs/image/物品色轮示意.png)

### Block gradients

Press `P` and open **Gradient workbench**. Choose two or more colors, or sample specific block faces. You can replace and lock individual positions, preview tiled textures and compare results.

The workbench reads game resources and active packs locally, even offline. Apply a result to the temporary wheel, inventory or a permanent wheel group. Export your gradient settings or candidate palette to reuse them later.

[Gradient Guide](docs/GRADIENT_GUIDE_en.md)

![Color nodes in the gradient workbench](./docs/image/颜色节点示例.png)

### Smart Pick Block

In Creative mode, aim at a block. A quick middle-click keeps vanilla Pick Block behavior. Hold for about 100 ms to open the wheel when at least two distinct candidates are available. Scroll to choose one and release to confirm.

The default **Context** mode considers nearby materials and recent picks. You can switch to **Adjacent** or **Range** in settings.

![Picking a nearby building material](./docs/image/智能中键候选轮盘.png)

### Block interaction reach

Both the server and client start with this feature disabled. In `config/lorian_arch_orbit/server.json`, the server administrator must set `features.reach_extension.enabled` to `true`. On the client, press `O` and turn on **Features → Reach extension**.

In Creative mode, hold `G` and scroll to change reach by one block per step. Hold the sneak key too for eight-block steps. The range is 5–128 blocks, subject to the server limit.

![Adjusting block interaction reach](./docs/image/交互距离修改.png)

### Connected-texture fixes

The mod fills exposed seams when only half of a bed, door or double chest remains. From 26.3 onward, the repaired ends of isolated straw bed heads and feet match the height of the straw base.

You can also enable individual fixes for standard walls, glass panes, extended pistons, the four narrow edges of Nether portals, and the sides and bottom of End portals. These fixes only affect rendering.

![Connected-texture fixes including straw beds, available from Minecraft 26.3](./docs/image/连接材质修复示例.png)

### Invisible blocks

Press `V` to show or hide barriers, light blocks and structure voids. Press `O` and open **Behavior** to choose which types to show. Structure voids (`minecraft:structure_void`) use the vanilla icon on a translucent magenta background. Selection and collision shapes stay the same.

![Visible markers for barriers, light blocks and structure voids](./docs/image/不可见方块显示.png)

### Distance mode

Install [Bobby](https://modrinth.com/mod/bobby), [Voxy](https://modrinth.com/mod/voxy) or both on Fabric. Click the **spyglass** beside the buttons on the title or pause menu. Your selection appears in bold yellow text inside square brackets. Click **Apply** to save it. Unavailable modes are greyed out. This screen works without YACL or Mod Menu.

| Title menu | Distance mode |
| :---: | :---: |
| ![Spyglass beside the Multiplayer button](./docs/image/远景模式入口.png) | ![Selecting Voxy while Bobby is active](./docs/image/远景模式选择.png) |

- **Normal view distance** turns off both features and keeps your caches.
- **Bobby full chunks** shows previously visited chunks in full detail beyond the server’s view distance, up to your client’s render distance.
- **Voxy distant terrain** records chunks you visit and draws distant terrain and buildings with simplified models.

After applying a change from the title screen, enter a world as usual. The selector only shows **Quit Game** when a restart is required. In a world, use the bottom button to save and quit to the title screen or disconnect from the server. The new mode takes effect when you rejoin.

On first use, Arch Orbit switches to normal view distance if both mods are enabled or only some of Voxy’s three switches are on. Minecraft 26.4.1 currently supports Bobby only.

## Documentation

- [Color Wheel Guide](docs/PALETTE_GUIDE_en.md) · [色轮使用教程](docs/PALETTE_GUIDE.md)
- [Gradient Guide](docs/GRADIENT_GUIDE_en.md) · [渐变配色教程](docs/GRADIENT_GUIDE.md)
- [Release history](UPDATE_NOTES.md)

Additional documentation in Chinese

- [Configuration and troubleshooting](CONFIGURATION.md) · [Version compatibility](docs/VERSION_COMPATIBILITY.md)
- [Project design](DESIGN.md) · [Local colors and candidate palettes](docs/HUEBLOCKS.md)
- [Upgrading Minecraft](docs/UPWARD_MIGRATION.md) · [Backporting](docs/DOWNWARD_MIGRATION.md)

## TODO

1. Editor GUI optimization

## Credits

- [LotTweaks](https://github.com/aruma256/LotTweaks) inspired the item wheels, smart pick and interaction reach.
- [Visible Barriers](https://github.com/AmyMialeeMods/visiblebarriers) inspired the invisible-block display.
- [HueBlocks](https://github.com/1280px/hueblocks) inspired the gradient workbench and provided the original candidate palettes.
- The lovely Jiu Hu (酒狐).

## License

[MIT License](LICENSE)
