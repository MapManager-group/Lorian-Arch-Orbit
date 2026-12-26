package com.davidblackcn.lorianarchorbit.client;

import com.davidblackcn.lorianarchorbit.config.ClientConfigDraft;
import com.davidblackcn.lorianarchorbit.fabric.client.compat.radial.PickItemSlotMode;
import com.davidblackcn.lorianarchorbit.fabric.client.compat.radial.RadialInputCompat;
import com.mojang.blaze3d.platform.InputConstants;
import dev.velolib.radial.RadialClient;
import dev.velolib.radial.api.RadialSlot;
import dev.velolib.radial.api.SlotActionContext;
import dev.velolib.radial.api.SlotModeRegistry;
import dev.velolib.radial.ui.screen.SlotEditorScreen;
import dev.velolib.radial.ui.screen.iconpicker.IconPickerScreen;
import dev.velolib.radial.ui.widget.DropdownButtonWidget;
import dev.velolib.radial.util.EncoderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.ArrayList;
import java.util.List;

import static com.davidblackcn.lorianarchorbit.client.InteractionSmoke.call;
import static com.davidblackcn.lorianarchorbit.client.InteractionSmoke.require;

/** Loaded only when the optional Radial mod is present in the Fabric test client. */
final class RadialInteractionSmoke {
    static void test(Minecraft client) throws Exception {
        var inventory = client.player.getInventory();
        var selected = inventory.getSelectedSlot();
        var original = inventory.getSelectedItem().copy();
        try {
            testKeys(client);
            testSlot(client);
            System.out.println("RADIAL_INTERACTION_SMOKE PASS");
        } finally {
            inventory.setItem(selected, original);
        }
    }

    private static void testKeys(Minecraft client) throws Exception {
        var inventory = client.player.getInventory();
        var wheel = ClientPaletteRuntime.wheelKey();
        var temporary = ClientPaletteRuntime.temporaryWheelKey();
        var radial = RadialClient.OPEN_RADIAL;
        var oldKey = InputConstants.getKey(radial.saveString());
        var oldTemporary = InputConstants.getKey(temporary.saveString());
        var manager = ClientConfigRuntime.configManager();
        var original = manager.client();
        try {
            inventory.setItem(inventory.getSelectedSlot(), ItemStack.EMPTY);
            CreativeInventoryHelper.setTemporaryPalette(List.of("minecraft:stone", "minecraft:dirt"));
            radial.setKey(InputConstants.getKey(wheel.saveString()));
            wheel.setDown(true);
            require(!ClientPaletteRuntime.canHandleCurrentInput(client) && !locksRadial(client),
                    "empty hand yields the shared key even with a temporary palette");
            for (var item : List.of(Items.STONE, Items.OAK_LOG, Items.STICK)) {
                inventory.setItem(inventory.getSelectedSlot(), new ItemStack(item));
                for (int press = 0; press < 3; press++) {
                    require(locksRadial(client), "held item reserves shared key on repeated presses: " + item);
                }
            }
            var info = (PlayerInfo) call(AbstractClientPlayer.class, client.player, "getPlayerInfo", new Class<?>[]{});
            var oldMode = info.getGameMode();
            try {
                call(PlayerInfo.class, info, "setGameMode", new Class<?>[]{GameType.class}, GameType.SURVIVAL);
                require(!client.player.isCreative() && locksRadial(client), "held item reserves shared key in survival");
            } finally {
                call(PlayerInfo.class, info, "setGameMode", new Class<?>[]{GameType.class}, oldMode);
            }
            var independent = InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_G);
            radial.setKey(independent);
            require(!locksRadial(client), "independent Radial shortcut stays available");
            wheel.setDown(false);
            inventory.setItem(inventory.getSelectedSlot(), ItemStack.EMPTY);
            require(temporary.isUnbound(), "temporary shortcut defaults unbound");
            temporary.setKey(independent);
            long now = ClientInteractionRuntime.nowMillis();
            ClientInteractionRuntime.inputs().tick(now - 1, true, client.level);
            temporary.setDown(true);
            require(locksRadial(client), "shared temporary shortcut reserves Radial with empty hand");
            ClientInteractionRuntime.inputs().tick(now, true, client.level);
            var lease = ClientPaletteRuntime.class.getDeclaredField("lease");
            lease.setAccessible(true);
            require(lease.get(null) != null, "dedicated temporary shortcut opens with empty hand");
            temporary.setDown(false);
            ClientInteractionRuntime.inputs().tick(now + 50, true, client.level);
            require(lease.get(null) == null, "temporary shortcut release closes wheel");

            radial.setKey(InputConstants.getKey(wheel.saveString()));
            inventory.setItem(inventory.getSelectedSlot(), new ItemStack(Items.STONE));
            wheel.setDown(true);
            var disabled = new ClientConfigDraft(original);
            disabled.setFeatureEnabled("palette_wheel", false);
            require(manager.save(disabled).successful(), "disable palette fixture");
            require(!locksRadial(client), "disabled palette releases the shared key");
        } finally {
            radial.setKey(oldKey);
            temporary.setDown(false);
            temporary.setKey(oldTemporary);
            wheel.setDown(false);
            ClientPaletteRuntime.resetGesture();
            require(manager.save(new ClientConfigDraft(original)).successful(), "restore palette fixture config");
        }
    }

    private static boolean locksRadial(Minecraft client) throws Exception {
        var locked = RadialClient.class.getDeclaredField("keyLocked");
        locked.setAccessible(true);
        locked.setBoolean(null, false);
        call(RadialInputCompat.class, null, "onStartClientTick", new Class<?>[]{Minecraft.class}, client);
        return locked.getBoolean(null);
    }

    private static void testSlot(Minecraft client) throws Exception {
        var mode = SlotModeRegistry.getRegisteredModes().get(Identifier.parse("lorian_arch_orbit:pick_item"));
        require(mode instanceof PickItemSlotMode, "pick-item mode registered by Arch Orbit");
        var slot = new RadialSlot("test", mode, "", "minecraft:stone");
        var context = new SlotActionContext() {
            public void closeScreen() { client.setScreenAndShow(null); }
            public void openSubmenu(List<RadialSlot> slots, int count) { }
            public boolean isRoot() { return true; }
        };
        mode.performAction(slot, context);
        require(client.player.getMainHandItem().is(Items.STONE), "legacy icon target");
        slot.mode = SlotModeRegistry.getDefaultMode();
        var editor = new SlotEditorScreen(slot);
        client.setScreenAndShow(editor);
        var dropdown = (DropdownButtonWidget<?>) editor.children().stream()
                .filter(DropdownButtonWidget.class::isInstance).findFirst().orElseThrow();
        click(editor, dropdown.getX() + 2, dropdown.getY() + 2);
        var menu = dropdown.getActiveMenu();
        require(menu != null, "mode dropdown opens");
        var options = menu.getClass().getDeclaredField("options");
        options.setAccessible(true);
        int index = ((List<?>) options.get(menu)).indexOf(mode);
        require(index >= 0, "pick-item mode in dropdown");
        var height = menu.getClass().getDeclaredField("itemHeight");
        height.setAccessible(true);
        int rowHeight = height.getInt(menu);
        menu.mouseScrolled(menu.getX() + 2, menu.getY() + 2, 0, -100);
        var scroll = menu.getClass().getDeclaredField("scrollAmount");
        scroll.setAccessible(true);
        click(editor, menu.getX() + 2, menu.getY() + (index + 0.5) * rowHeight - scroll.getDouble(menu));
        require(slot.mode == mode, "mouse selection switches to pick-item mode");
        var select = (Button) editor.children().stream().filter(w -> w instanceof Button button
                && button.getMessage().equals(Component.translatable("radial.mode.lorian_arch_orbit.select_target")))
                .findFirst().orElseThrow();
        click(editor, select.getX() + 2, select.getY() + 2);
        require(client.gui.screen() instanceof IconPickerScreen, "target picker opens");
        client.gui.screen().onClose();
        require(client.gui.screen() == editor && editor.children().size() > 5, "picker returns to populated editor");

        var layout = LinearLayout.vertical();
        mode.buildEditorWidgets(editor, slot, 300, layout);
        var edits = new ArrayList<EditBox>();
        layout.visitWidgets(widget -> { if (widget instanceof EditBox box) edits.add(box); });
        require(edits.size() >= 2 && slot.value.equals("minecraft:stone"), "editing freezes legacy target");
        edits.get(1).setValue("minecraft:dirt");
        mode.performAction(slot, context);
        require(slot.itemId.equals("minecraft:dirt") && client.player.getMainHandItem().is(Items.STONE),
                "icon-only change preserves legacy target");
        edits.get(1).setValue("minecraft:stone");
        var named = new ItemStack(Items.DIRT);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Smoke target"));
        edits.getFirst().setValue(EncoderUtils.toGiveCommandString(named, client.level.registryAccess()));
        mode.performAction(slot, context);
        require(ItemStack.isSameItemSameComponents(named, client.player.getMainHandItem()), "explicit target with components");
        require(slot.itemId.equals("minecraft:stone"), "target editing preserves icon");
        edits.getFirst().setValue("invalid:missing");
        mode.performAction(slot, context);
        require(ItemStack.isSameItemSameComponents(named, client.player.getMainHandItem()), "invalid target must not fall back");
    }

    private static void click(SlotEditorScreen editor, double x, double y) {
        editor.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
    }
}
