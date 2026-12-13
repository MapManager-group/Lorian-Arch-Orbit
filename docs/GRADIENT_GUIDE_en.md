# Gradient Guide

[Back to README](../README_en.md) · [Color Wheel Guide](PALETTE_GUIDE_en.md) · [中文](GRADIENT_GUIDE.md)

For a wall that fades from light to dark, try sandstone at one end and deepslate at the other. The workbench can find materials for the positions in between. This example uses an eight-block wall.

## Generate your first gradient

1. In Creative mode, press `P` and choose **Gradient workbench**. The client reads game textures and active resource packs locally, even offline. Wait for the texture, block and candidate counts at the top. If the calculation fails, click **Recalculate**.
2. Keep the default **Building blocks** set and `OkLAB`. Change the face filter to **Sides**. In a small window, scroll down in **Settings** to find these controls.
3. Select the first color node, click **Pick block** and search for sandstone. Select sandstone, choose a side face in the right panel and click **Use texture**. Set **Qty** to `8` for this node.
4. Select the second node and choose a side face of deepslate the same way. The last node has no quantity field.
5. Click **Generate**. The result has eight positions. The default sequence view may show fewer tiles if consecutive positions use the same material.
6. Select **Temporary wheel** at the bottom and click **Apply**. Return to the game, tap `R` three times and hold the third press. Scroll to switch materials. You can also assign a dedicated key to **Temporary Palette (hold)** in Controls.

![Color nodes, filters and generated blocks](image/渐变生成示例.png)

The screenshots in this guide use the default resources in Minecraft 26.4. Your game version, resource packs and filters can change the candidate count and the materials you see.

## Set color nodes

Each node specifies a color along the gradient. Sample a texture with **Pick block** or **Held block**, or enter a six-digit hex color such as `E0C9A2` or `#E0C9A2`.

**Qty** is the length of the segment from this node to the next, including both endpoints. Enter 2–128 positions. Adjacent segments share a node. For example, three nodes with two eight-block segments produce `8 + 8 - 1 = 15` positions. One block type can appear several times.

- Use **Add** and **Remove** to set up 2–16 nodes.
- Use **Move earlier** and **Move later** to change their order. Each node takes its quantity with it.
- **Reverse** swaps the endpoints and reverses the segment lengths.

If you have locked positions, the workbench asks before clearing them when you add, remove, move or reverse nodes, or change a segment length. Cancel to keep your previous settings and locks.

## Choose a block face

In **Pick block**, search by item name, registry ID or texture filename. The grid shows the textures used for matching by default. Switch to **Item icons** for the inventory view.

1. Click a block or select it with `Enter` to preview its textures on the right.
2. Choose the top, bottom or a particular side. If several textures are available for a face, click the numbered **Texture** button to cycle through them.
3. Check the color and placement information and click **Use texture**.

![Selecting a block face and texture in the right panel](image/选择方块示例.png)

The face determines which texture supplies the color. Place the block in the world according to the placement information in the preview. If you can preview a texture but can’t select it, check whether it has color data and whether your current filters allow it.

## Filter the candidates

The workbench selects the closest color from the eligible block textures. New gradients default to **Building blocks**. Imported plans keep their saved block set.

| Goal | What to do |
| --- | --- |
| Match a wall or floor | Choose **Sides** for walls or **Top** for floors. You can also specify a compass direction |
| Find more materials | Choose **All local candidates**, then narrow the results. With default Minecraft 26.4 resources, this includes all 25 new blocks |
| Use a preselected set of materials | Choose **Current wheel group** and select a primary or secondary group. Switching editor pages keeps this choice. Select another group if you delete the original |
| Exclude a texture | Open **Edit candidates** in the block set menu. Click an entry to exclude it. A red line marks exclusions. Search to exclude matches in bulk, or click **Include all** |
| Compare matching methods | `OkLAB` approximates perceived color differences. `RGB` compares red, green and blue channels. Generate a result with each and compare them |

A candidate combines an item with a texture, so a single block can contribute multiple candidates. Hover over the status line for skipped resources and reasons. Tinted faces, special renderers and models the client can’t resolve may have no usable textures.

## Refine a position

Click any position in the result to see its target color and up to eight close alternatives. Click **Find more** to browse further options, or **Inspect faces** to check the available textures.

Choosing a replacement locks that position. When you generate again, the locked block stays in place and the other positions update. If the same block appears several times, you can edit each occurrence separately. Click **Unlock** to allow automatic matching again, or **Use as node** to set the selected color node from that position.

Changing a color or color space keeps the locks. If new filters or resource packs exclude a locked block, replace or unlock it before generating again. After a settings change, you can still see the old result, but you need to generate again before applying the new settings.

## Preview and compare

### Texture tiles

Switch from **Block sequence** to **Texture tiles** in the results panel. The preview keeps the full sequence and repeats it four times across the gradient. Under **View**, choose a horizontal or vertical layout and tile size 16, 24 or 32. Scroll or use the arrow keys to see the rest of the preview.

To recreate the example below, use sandstone, terracotta, red terracotta and nether bricks as your four nodes. Set each segment to `7`. The three segments share two endpoints, so each row has `7 × 3 − 2 = 19` blocks.

![Checking material transitions with tiled textures](image/纹理平铺示例.png)

The preview uses textures from your active resource packs. It does not simulate lighting, biome tinting or full block models. Try a row of blocks in the actual build to see the effect.

The sequence view hides consecutive positions with the same item and texture by default. Turn off **Hide repeats** under **View** to see each one. Tiling, refinement, the temporary wheel and inventory keep every position.

### Compare two results

1. Generate the first result and choose **View → Keep result for comparison**.
2. Change the colors, filters or matching method and generate again.
3. Choose **View → Compare results** to scroll through both results together.

Keeping another result replaces the previous comparison. Closing the entire editor clears it.

## Apply the result

Choose the target at the bottom and click **Apply** at the lower right.

| Target | What happens |
| --- | --- |
| Temporary wheel | Keeps the complete sequence, including repeats. Use the triple-press gesture in Creative mode. Restarting the game clears the wheel |
| Inventory | Creative mode only. Replaces items starting with the first hotbar slot. The first nine positions fill the hotbar and the rest go into the main inventory. For more than 36 positions, use the temporary wheel |
| New group | Creates a draft with duplicate item IDs removed. You need at least two distinct items. Click **Save** when you return to the palette editor |
| Replace group | Replaces the members of the selected group. The same rules for removing duplicates and saving apply |

Permanent groups store items. Different faces of the same block become one member, and the placement direction is not saved.

### Restore your items

After switching items with the temporary wheel or applying a gradient to inventory, open the gradient workbench and click **Restore items** at the lower left. Each affected slot returns to its state before the first change, including counts and components. Applying several gradients keeps that first backup for each slot.

**Restoring replaces the current contents of those slots.** Move anything you added there if you want to keep it. Restoration clears the backup. The backup also expires when you disconnect or switch players. Ordinary primary and secondary wheel selections do not create backups.

## Save settings for later

Open **Plans & palettes**, choose **Export gradient** or **Export palette**, then choose **Copy JSON** or **Save JSON file**. Files go in your game instance’s `config/lorian_arch_orbit/gradient-plans/` directory. Use **Load file** or **Import clipboard** from the same menu to load them later.

| Export | Saved data | On import |
| --- | --- | --- |
| Gradient | Node colors and textures, segment lengths, color space, block set, face filter and exclusions | After confirmation, replaces settings and clears results and locks. Missing block nodes keep their saved colors |
| Palette | Filters and exclusions | Keeps nodes and locks. Generate again before applying |

Neither file includes generated results, position locks, the application target or the comparison. If a plan references a missing group or preset, restore that source first. To send someone your chosen items, save them as a permanent group and follow the [wheel sharing instructions](PALETTE_GUIDE_en.md#share-and-import).

## Close the editor and reload data

The upper-right menu switches to the palette editor. **Back** at the lower right returns to the editor home page. Both keep the current settings. Press `Esc` to close an open menu or exit the editor. Unapplied gradients and unsaved groups trigger a confirmation. To continue adjusting a gradient later, export its settings before leaving, even if you clicked **Apply**.

The client reads textures on startup and resource reload. Generate again after changing resource packs. Plans export in format 2 and import in formats 1 and 2. For more details, see [Local colors and candidate palettes](HUEBLOCKS.md) and [Configuration and troubleshooting](../CONFIGURATION.md), both in Chinese.
