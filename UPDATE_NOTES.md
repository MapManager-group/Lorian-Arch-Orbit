# Lorian’s Arch Orbit · Update Notes

## v1.3.2 · Minecraft 26.2, 26.3 and 26.4.1

- 🔧 chore(migration) Move the 26.4 builds to Minecraft 26.4.1 on Fabric and NeoForge. Existing wheel groups and settings carry over.
- ✨ feat(radial) Enable optional Radial 3.3.1 integration on Fabric 26.4.1. Share a shortcut with the wheel and use **Pick Item** with a target independent of its icon.
- 🐛 fix(options) On Fabric 26.2 and 26.3, fill in missing YOSBR defaults when a launcher creates an empty or language-only options file. Preserve the launcher's language and font settings, resource pack order and subsequent player edits.
- 🐛 fix(distance) Show **Quit Game** in the title screen selector only when a restart is required. In a world, save and leave or disconnect, then rejoin to use the new mode.

## v1.3.1 · Minecraft 26.2, 26.3 and 26.4

- 🐛 fix(connected-textures) Fix startup crashes with Optimized Block Entities 1.3.0–1.3.2. Restore missing faces on isolated double chest halves while preserving lid and latch animations.
- 🔧 chore(neoforge) Use `iconFile` on 26.2 and 26.3 to remove Arch Orbit’s deprecated logo field warning.
- ✨ feat(distance) Add a spyglass button to the Fabric title and pause menus when Bobby or Voxy is installed. Choose normal view distance, Bobby full chunks or Voxy distant terrain. Minecraft 26.4 currently supports Bobby only.
- ✨ feat(distance) Highlight the selection in bold yellow brackets and show the active and pending modes separately. After saving, quit from the title screen or leave the current world directly from the selector. In-world changes take effect on rejoining. Existing caches and unrelated settings are preserved. Conflicting or partial combinations reset to normal view distance on first use.

## v1.3.0 · Minecraft 26.2, 26.3 and 26.4

- ✨ feat(migration) Add Minecraft 26.4 builds for Fabric and NeoForge. Adapt the wheel and gradient editors to the new rendering and mouse coordinate APIs.
- ✨ feat(invisible-blocks) Show structure voids with a translucent magenta marker. Press `V` to toggle markers and use the **Behavior** tab in the YACL settings to choose each block type independently. The action bar lists the enabled types.
- 🐛 fix(connected-textures) On 26.3 and 26.4, fill the transparent end of an isolated straw bed head and align both exposed ends with the straw base. Preserve visible end textures supplied by resource packs.
- 🐛 fix(gradient) Restore candidates in the default **Building blocks** palette and recognize the legacy `build` identifier in imported recipes and candidate sets.
- ✨ feat(palette) On 26.4, include all 25 new blocks in **Block Types**, **Block Families**, **Color Gradients** and **All local candidates**. Support side textures for ice crystals and icicles. Add the `Flurry` music disc to the disc group.
- 🔧 chore(compat) Bring the v1.2.1 wheel and localization updates to 26.2. Optional Radial integration remains available on Fabric for 26.2 and 26.3 only.
- 📝 docs(guides) Refresh the Chinese and English guides and screenshots, including local color matching and version-specific features.

## v1.2.1 · Minecraft 26.3

- ✨ feat(palette) Rename **Block Color Gradients** to **Color Gradients** and reorganize the built-in preset into 39 groups covering colors, shapes and uses.
- 💄 style(palette) Show the wheel tier and preset on a third line below the crosshair. Expand dense wheels, reduce spacing and draw the selected item on top of its neighbors.
- 💬 fix(localization) Translate wheel animations, indicator styles and smart pick modes into Chinese. Rename the editor setting to **Palette editor**.

## v1.2.0 · Minecraft 26.2 and 26.3

- ✨ feat(migration) Add Minecraft 26.3 builds for both loaders, include 87 new block items in the color preset and restore editor selection, right-click removal and drag sorting on 26.3.
- ✨ feat(gradient) Replace HueBlocks downloads with local color calculation from active block states, models and textures. Account for resource pack overrides, transparency and animation timing. Cache results and refresh them on resource reload.
- 🐛 fix(gradient) Keep the colors of missing block stops after a resource change, flag missing locks and invalidate stale results. Export recipes and candidate sets in format 2 with full texture IDs and retain format 1 import support.
- ✨ feat(defaults) Set **Building blocks**, **Block Color Gradients** and `EXPAND` as the defaults for new gradients, primary wheels and wheel animations. Preserve existing settings and smooth out sequential wheel animation.
- ✨ feat(palette) Add a separate, initially unbound key to hold open the temporary wheel, even with an empty hand.
- 🐛 fix(radial) On Fabric, reserve a shared key for the wheel when the main hand holds an item and yield to Radial when empty. Separate the **Pick Item** target from its icon, keep old slots working and fix the blank editor with Radial 3.2 on 26.2.

## v1.1.0 · Minecraft 26.2

- ✨ feat(gradient) Introduce the HueBlocks-based gradient builder with multiple stops, OkLAB and RGB matching, face and texture selection, candidate filters, locked results, texture tiling and comparison. Share recipes and candidate sets through JSON or the clipboard.
- ✨ feat(palette) Apply gradients to the creative inventory, a permanent group or a temporary wheel that preserves repeated entries. Triple-tap `R` and hold the third press to open the temporary wheel.
- ✨ feat(editor) Open both editors from `P`, retain drafts and previews across pages and warn about unsaved changes. Adapt layouts to GUI scale and keep every wheel item accessible by scrolling.
- 💄 style(palette) Add configurable target positions, rotation directions and indicator styles. Center large wheel previews on the selected item so adjacent entries match scrolling.
- ✨ feat(compat) Add optional Radial integration on Fabric, including a shared shortcut and the component-aware **Pick Item** slot mode.
- 🐛 fix(connected-textures) Repair exposed faces on stacked glass panes and remaining halves of double chests. Preserve chest animations and support closed chests rendered by Optimized Block Entities.
- 📝 docs(guides) Add illustrated wheel and gradient guides in Chinese and English and update the mod icon.

## v1.0.1 · Minecraft 26.2

- 🐛 fix(editor) Prevent overlapping controls in compact layouts, realign creative tabs and add a draggable member scrollbar with automatic scrolling while reordering.
- 💬 fix(localization) Correct the keybinding category name in the controls screen.

## v1.0.0 · Minecraft 26.2

- ✨ feat(palette) Release the two-layer item wheel on Fabric and NeoForge with built-in presets, an in-game editor, live previews and group sharing through the clipboard or JSON files.
- ✨ feat(smart-pick) Keep vanilla middle-click picking and offer adjacent, range and context wheels on hold.
- ✨ feat(reach) Add server-authorized block reach adjustment with `G` and the scroll wheel, a distance display and server-side permission checks.
- ✨ feat(connected-textures) Fill exposed faces on walls, beds, doors, extended pistons and Nether and End portals.
- ✨ feat(invisible-blocks) Toggle barriers and light blocks with `V`, with separate filters and visible light levels.
- ✨ feat(config) Add configurable shortcuts, optional YACL settings, configuration backups and live reloading.
