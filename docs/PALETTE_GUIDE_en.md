# Color Wheel Guide

[Back to README](../README_en.md) · [Gradient Guide](GRADIENT_GUIDE_en.md) · [中文](PALETTE_GUIDE.md)

## Try the wheel

1. Enter **Creative mode** and hold **red concrete** in your main hand.
2. Hold `R` to see the default primary wheel with other red materials. Scroll to switch items and release `R` to continue building.
3. Select red concrete again. Tap `R` twice and hold the second press. Check the wheel name and preset below the crosshair to compare the two selections.

**Scrolling immediately replaces the item in your selected hotbar slot.** The primary and secondary wheels do not back up items, so start with a slot you can overwrite.

![Opening the primary wheel with red concrete](image/物品色轮示意.png)

Below the crosshair, the three lines show the item name, your position in the group and the active wheel with its preset. If a large group only partly fits on screen, keep scrolling to reach the remaining items.

## Primary, secondary and temporary wheels

| Wheel | Default gesture | Source |
| --- | --- | --- |
| Primary | Hold `R` | A primary group matching the held item. Defaults to **Color Gradients** |
| Secondary | Tap `R` twice and hold the second press | A secondary group matching the held item. Defaults to **Block Families** |
| Temporary | Tap `R` three times and hold the third press | The result you applied to the temporary wheel in the [gradient workbench](GRADIENT_GUIDE_en.md) |

Primary and secondary groups need at least two distinct, valid members. The temporary wheel works with an empty hand, preserves repeated blocks and clears when you restart the game. For direct access, bind **Temporary Palette (hold)** in Minecraft’s Controls menu to a different key from the regular wheel. It starts unbound.

### Choose a preset

With YACL installed, press `O` and open **Behavior** to set **Default primary wheel** and **Default secondary wheel** independently. Switching presets preserves your custom groups.

| Preset | Use it to |
| --- | --- |
| Block Types | Change materials while keeping the shape, such as stairs, slabs or walls |
| Block Families | Switch between parts of the same material family |
| Color Gradients | Browse similar colors. The 39 groups also include items organized by shape or use |

All three presets include the 25 new blocks in 26.4. For instance, hold snow brick stairs to browse other stairs in **Block Types** or snow and snow bricks in **Block Families**. The new Flurry disc is in the music disc group under **Color Gradients**.

## Edit your own wheels

Press `P` in a world and open **Palette editor**. From left to right, the panels show groups, items, a wheel preview and members. In a small window, use the tabs to switch panels.

![Groups, items, the wheel preview and members](image/色轮编辑器示例.png)

### Create a group

1. Choose **Primary wheel** or **Secondary wheel** at the upper left. Click **New** above the group list.
2. Give the group a name such as “Facade” above the members list. Search the item list by name or registry ID. Left-click sandstone, smooth sandstone and cut sandstone to add them.
3. Drag members to reorder them. Right-click to remove one. Check the preview and click **Save** at the lower right. This saves changes to both wheels.
4. Close the editor, hold any material you added and use the gesture for the wheel you edited.

`Shift` + left-click an item in the browser to set the group icon without adding a member. To preserve a custom name or other components, choose **Add held item (exact components)**. The wheel looks for exact component matches before matching by item ID. If several groups on the same wheel match in the same way, the first one wins.

### Manage groups

| Action | Result |
| --- | --- |
| **Actions → Copy** | Make a copy you can edit separately |
| **Actions → Delete** | Remove a custom group or restore the default members of a built-in group |
| **Undo** | Revert the last edit to the draft |
| **File → Restore defaults** | After confirmation, reset all groups on both wheels to the selected presets |

Click **Save** to write these changes. Export any custom groups you want to keep before restoring all defaults.

## Share and import

### Send groups to someone else

Open **File → Share** and select custom or modified groups. `P` indicates a primary group and `S` a secondary group. Name the package and choose **Copy share code** or **Export JSON**. To share the steps used to generate a gradient, export its settings separately in the gradient workbench.

### Import a package

1. Copy the share code to your clipboard or place the JSON file in `config/lorian_arch_orbit/palette-shares/` in your game instance.
2. Open **File → Import**. Select the package and check the group count and missing members. Click **Refresh** if you just added the file.
3. If a group ID already exists on the same wheel, choose **keep both**, **replace** or **skip**. Click **Import**.
4. Review the imported groups in the draft and click **Save**.

## Customize the display

Press `O` and open **Behavior**. The primary, secondary and temporary wheels and the editor preview share these settings.

- **Target item position** places the selected item at the bottom by default. You can also choose the top, left or right. The selected item appears slightly larger.
- **Wheel rotation direction** sets the direction when scrolling up. The default is clockwise. Reversing it keeps the saved member order.
- **Indicator style** offers Vanilla, Arrow, Pointer and None. With the indicator hidden, the selected item still appears larger.
- **Palette animation** defaults to Expand. Choose Clockwise to reveal the items in order or Off to disable the animation.

## Switch pages and exit

Use the upper-right menu to switch to the gradient workbench, or **Back** at the lower right to return to the editor home page. Both keep your draft and search. Press `Esc` to close an open menu or exit the editor. You’ll be asked to confirm before discarding unsaved groups or unapplied gradients.

## If the wheel won’t open

- Enter Creative mode and check **Features → Palette wheel**. For primary and secondary wheels, make sure the item in your main hand belongs to a valid group on that wheel.
- If you keep getting the primary wheel, make the first taps shorter. Press again within 250 ms of releasing the key and hold the final press.
- For the temporary wheel, select **Temporary wheel** and click **Apply** in the gradient workbench. Generating a preview alone won’t update the wheel.
- Search for `Lorian’s Arch Orbit` in Controls and check for conflicts with other mods.

### Radial shared keys and target items

Radial is optional on all three Fabric versions. Choose the [Radial build for your Minecraft version](VERSION_COMPATIBILITY.md#运行依赖). All three built-in wheels work without Radial on both Fabric and NeoForge.

When the regular wheel shares a key with Radial and the palette feature is enabled, **a nonempty main hand reserves the key for this mod**. This applies even without a matching group or outside Creative mode. The offhand has no effect. With an empty main hand, Radial takes the key and its screen interrupts the multi-press gesture. For empty-hand access to the temporary wheel, give it a dedicated key. You can also bind Radial and the regular wheel separately.

Radial’s **Pick Item** action lets you configure the target independently of the icon. Click **Select item** to browse, or **Use held item** to copy the held stack with its components. A blank target uses the icon item. An invalid nonempty target blocks the action. Pick Item only works in Creative mode.

See [Configuration and troubleshooting](../CONFIGURATION.md) for more settings in Chinese.
