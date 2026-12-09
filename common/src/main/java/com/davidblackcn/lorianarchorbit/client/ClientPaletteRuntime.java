package com.davidblackcn.lorianarchorbit.client;

import com.davidblackcn.lorianarchorbit.config.WheelConfigSnapshot;
import com.davidblackcn.lorianarchorbit.interaction.GestureRegistration;
import com.davidblackcn.lorianarchorbit.interaction.InputGesture;
import com.davidblackcn.lorianarchorbit.interaction.InputGestureEvent;
import com.davidblackcn.lorianarchorbit.interaction.PressTiming;
import com.davidblackcn.lorianarchorbit.interaction.RadialAnimationMode;
import com.davidblackcn.lorianarchorbit.interaction.RadialMenuSnapshot;
import com.davidblackcn.lorianarchorbit.interaction.ScrollAccumulator;
import com.davidblackcn.lorianarchorbit.interaction.WheelLease;
import com.davidblackcn.lorianarchorbit.interaction.WheelPriority;
import com.davidblackcn.lorianarchorbit.palette.PaletteGroup;
import com.davidblackcn.lorianarchorbit.palette.PaletteLookup;
import com.davidblackcn.lorianarchorbit.palette.PaletteLayerGestureState;
import com.davidblackcn.lorianarchorbit.palette.PaletteMember;
import com.davidblackcn.lorianarchorbit.palette.PaletteWheelRules;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ClientPaletteRuntime {
    private static final String OWNER = "palette_wheel";
    private static KeyMapping openWheel;
    private static KeyMapping openEditor;
    private static KeyMapping openTemporary;
    private static GestureRegistration temporaryRegistration;
    private static boolean temporaryKeyActive;
    private static GestureRegistration gestureRegistration;
    private static WheelLease lease;
    private static RadialMenuSnapshot<PaletteEntry> radial;
    private static PaletteLayerGestureState.Layer activeLayer;
    private static String lastBinding;
    private static final PaletteLayerGestureState LAYER_GESTURE = new PaletteLayerGestureState();
    private static final ScrollAccumulator SCROLL = new ScrollAccumulator();

    private ClientPaletteRuntime() {
    }

    public static synchronized void initialize(KeyMapping.Category category) {
        if (gestureRegistration != null) {
            return;
        }
        openWheel = new KeyMapping("key.lorian_arch_orbit.palette_wheel", InputConstants.KEY_R, category);
        openEditor = new KeyMapping("key.lorian_arch_orbit.palette_editor", InputConstants.KEY_P, category);
        KeyMappingRegistry.register(openWheel);
        KeyMappingRegistry.register(openEditor);
        openTemporary = new KeyMapping("key.lorian_arch_orbit.temporary_palette", InputConstants.UNKNOWN.getValue(), category);
        KeyMappingRegistry.register(openTemporary);
        gestureRegistration = ClientInteractionRuntime.inputs().register(
                OWNER,
                new PressTiming(180, 250),
                ClientPaletteRuntime::bindingToken,
                openWheel::isDown,
                ClientPaletteRuntime::enabled,
                ClientPaletteRuntime::onGesture
        );
        temporaryRegistration = ClientInteractionRuntime.inputs().register(
                OWNER + ".temporary", new PressTiming(180, 250), openTemporary::saveString,
                openTemporary::isDown, () -> enabled() && !openTemporary.isUnbound()
                        && !openTemporary.saveString().equals(openWheel.saveString()),
                ClientPaletteRuntime::onTemporaryGesture);
    }

    public static void tick(Minecraft minecraft) {
        CreativeInventoryHelper.syncPlayer(minecraft);
        while (openEditor != null && openEditor.consumeClick()) {
            if (minecraft.gui.screen() == null) {
                minecraft.setScreenAndShow(EditorSession.open(null));
            }
        }
    }

    public static KeyMapping wheelKey() {
        return openWheel;
    }

    /** Shared-key ownership does not depend on whether the next palette layer exists. */
    public static boolean shouldBlockRadialInput(Minecraft minecraft) {
        return openWheel != null && enabled() && minecraft.gui.screen() == null
                && minecraft.isWindowActive() && minecraft.player != null && minecraft.gameMode != null
                && !minecraft.player.getInventory().getSelectedItem().isEmpty();
    }

    public static boolean canHandleCurrentInput(Minecraft minecraft) {
        if (openWheel == null
                || !enabled()
                || minecraft.gui.screen() != null
                || !minecraft.isWindowActive()
                || minecraft.player == null
                || minecraft.gameMode == null
                || !minecraft.player.isCreative()) {
            return false;
        }
        ItemStack held = minecraft.player.getInventory().getSelectedItem();
        if (held.isEmpty()) {
            return false;
        }
        if (lease != null && lease.active()) return true;
        return resolve(minecraft, LAYER_GESTURE.nextLayer(ClientInteractionRuntime.nowMillis()), held).isPresent();
    }

    public static KeyMapping temporaryWheelKey() { return openTemporary; }

    public static boolean canHandleTemporaryInput(Minecraft minecraft) {
        return openTemporary != null && !openTemporary.isUnbound() && enabled()
                && !openTemporary.saveString().equals(openWheel.saveString())
                && minecraft.gui.screen() == null && minecraft.isWindowActive()
                && minecraft.player != null && minecraft.gameMode != null && minecraft.player.isCreative()
                && resolve(minecraft, PaletteLayerGestureState.Layer.TEMPORARY,
                        minecraft.player.getInventory().getSelectedItem()).isPresent();
    }

    public static synchronized void configsChanged() {
        resetGesture();
    }

    public static synchronized void closeRuntime() {
        close(false);
        LAYER_GESTURE.reset();
        lastBinding = null;
        CreativeInventoryHelper.clearSession();
        temporaryKeyActive = false;
        if (temporaryRegistration != null) {
            temporaryRegistration.close();
            temporaryRegistration = null;
        }
        if (gestureRegistration != null) {
            gestureRegistration.close();
            gestureRegistration = null;
        }
    }

    private static boolean enabled() {
        boolean enabled = ClientConfigRuntime.configManager().client().featureEnabled(OWNER);
        if (!enabled) resetGesture();
        return enabled;
    }

    private static String bindingToken() {
        String binding = openWheel.saveString();
        if (!binding.equals(lastBinding)) resetGesture();
        lastBinding = binding;
        return binding;
    }

    public static synchronized void resetGesture() {
        temporaryKeyActive = false;
        LAYER_GESTURE.reset();
        close(false);
    }

    private static synchronized void onTemporaryGesture(InputGestureEvent event) {
        if (event.gesture() == InputGesture.PRESSED) {
            resetGesture();
            temporaryKeyActive = true;
            open(PaletteLayerGestureState.Layer.TEMPORARY, event.timestampMillis());
        } else if (temporaryKeyActive && (event.gesture() == InputGesture.RELEASED
                || event.gesture() == InputGesture.CANCELLED)) {
            temporaryKeyActive = false;
            close(event.gesture() == InputGesture.RELEASED);
        }
    }

    private static synchronized void onGesture(InputGestureEvent event) {
        if (temporaryKeyActive) return;
        LAYER_GESTURE.accept(event).ifPresent(layer -> {
            close(false);
            open(layer, event.timestampMillis());
        });
        if (event.gesture() == InputGesture.RELEASED || event.gesture() == InputGesture.CANCELLED) {
            close(true);
        }
    }

    private static void open(PaletteLayerGestureState.Layer layer, long nowMillis) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameMode == null || !minecraft.player.isCreative()) {
            return;
        }
        ItemStack held = minecraft.player.getInventory().getSelectedItem();
        if (held.isEmpty() && layer != PaletteLayerGestureState.Layer.TEMPORARY) {
            return;
        }
        ResolvedPalette resolved = resolve(minecraft, layer, held).orElse(null);
        if (resolved == null) {
            return;
        }
        List<PaletteEntry> entries = resolved.entries();
        int selectedIndex = resolved.selectedIndex();
        WheelLease claimed = ClientInteractionRuntime.wheel().claim(
                OWNER, WheelPriority.PALETTE_WHEEL, ClientPaletteRuntime::onScroll, ClientPaletteRuntime::revoked
        ).orElse(null);
        if (claimed == null) {
            return;
        }
        lease = claimed;
        activeLayer = layer;
        radial = new RadialMenuSnapshot<>(entries, selectedIndex);
        ClientInteractionRuntime.hud().showPaletteRadial(
                OWNER, hudSnapshot(radial), animationMode(), nowMillis, tierLabel(layer)
        );
        showSelectedName();
    }

    private static Optional<ResolvedPalette> resolve(Minecraft minecraft, PaletteLayerGestureState.Layer layer, ItemStack held) {
        if (layer == PaletteLayerGestureState.Layer.TEMPORARY) {
            List<PaletteEntry> entries = new ArrayList<>();
            int selectedIndex = -1;
            for (String item : CreativeInventoryHelper.temporaryPalette()) {
                PaletteMember member = new PaletteMember(item);
                var stack = ClientPaletteItemCodec.resolve(minecraft, member);
                if (stack.isPresent()) {
                    if (!held.isEmpty() && selectedIndex < 0 && ItemStack.isSameItemSameComponents(held, stack.get())) {
                        selectedIndex = entries.size();
                    }
                    entries.add(new PaletteEntry(member, stack.get()));
                }
            }
            return entries.isEmpty() ? Optional.empty() : Optional.of(new ResolvedPalette(entries, Math.max(0, selectedIndex)));
        }
        WheelConfigSnapshot config = layer == PaletteLayerGestureState.Layer.PRIMARY
                ? ClientConfigRuntime.configManager().primaryWheel()
                : ClientConfigRuntime.configManager().secondaryWheel();
        var match = PaletteLookup.find(
                config.typedGroups(), held,
                ClientPaletteItemCodec::itemMatches,
                (member, stack) -> ClientPaletteItemCodec.exactMatches(minecraft, member, stack)
        );
        if (match.isEmpty()) {
            return Optional.empty();
        }
        PaletteGroup group = match.get().group();
        List<PaletteEntry> entries = new ArrayList<>();
        int selectedIndex = 0;
        for (int index = 0; index < group.members().size(); index++) {
            PaletteMember member = group.members().get(index);
            var stack = ClientPaletteItemCodec.resolve(minecraft, member);
            if (stack.isPresent()) {
                int duplicate = -1;
                for (int entryIndex = 0; entryIndex < entries.size(); entryIndex++) {
                    if (ItemStack.isSameItemSameComponents(entries.get(entryIndex).stack, stack.get())) {
                        duplicate = entryIndex;
                        break;
                    }
                }
                if (duplicate >= 0) {
                    if (index == match.get().memberIndex()) {
                        selectedIndex = duplicate;
                    }
                    continue;
                }
                if (index == match.get().memberIndex()) {
                    selectedIndex = entries.size();
                }
                entries.add(new PaletteEntry(member, stack.get()));
            }
        }
        if (!PaletteWheelRules.canOpen(entries.size())) {
            return Optional.empty();
        }
        return Optional.of(new ResolvedPalette(entries, selectedIndex));
    }

    private static synchronized boolean onScroll(double amountX, double amountY) {
        if (radial == null || lease == null || !lease.active()) {
            return false;
        }
        double amount = amountY != 0.0 ? amountY : amountX;
        int steps = SCROLL.add(amount);
        if (steps != 0) {
            int selectionSteps = ClientConfigRuntime.configManager().client().paletteRotationDirection().selectionSteps(steps);
            radial = radial.rotate(selectionSteps);
            ClientInteractionRuntime.hud().rotateRadial(
                    OWNER, hudSnapshot(radial), selectionSteps, ClientInteractionRuntime.nowMillis()
            );
            radial.selected().ifPresent(entry -> {
                if (activeLayer == PaletteLayerGestureState.Layer.TEMPORARY) {
                    CreativeInventoryHelper.replaceSelectedSlotWithBackup(Minecraft.getInstance(), entry.stack);
                } else {
                    CreativeInventoryHelper.replaceSelectedSlot(Minecraft.getInstance(), entry.stack);
                }
            });
            showSelectedName();
        }
        return true;
    }

    private static void showSelectedName() {
        if (radial == null) {
            return;
        }
        radial.selected().ifPresent(selected -> ClientInteractionRuntime.hud().showNumeric(OWNER,
                selected.stack.getHoverName()));
    }

    private static Component tierLabel(PaletteLayerGestureState.Layer layer) {
        Component level = switch (layer) {
            case PRIMARY -> Component.translatable("palette_editor.lorian_arch_orbit.layer.primary");
            case SECONDARY -> Component.translatable("palette_editor.lorian_arch_orbit.layer.secondary");
            case TEMPORARY -> Component.translatable("palette_editor.lorian_arch_orbit.layer.temporary");
        };
        if (layer == PaletteLayerGestureState.Layer.TEMPORARY) return level;
        var client = ClientConfigRuntime.configManager().client();
        var preset = layer == PaletteLayerGestureState.Layer.PRIMARY
                ? client.primaryPalettePreset()
                : client.secondaryPalettePreset();
        String presetKey = switch (preset) {
            case ITEM_TAG_A -> "config.lorian_arch_orbit.palette_wheel.preset.item_tag_a";
            case ITEM_TAG_B -> "config.lorian_arch_orbit.palette_wheel.preset.item_tag_b";
            case COLOR_CATEGORIES -> "config.lorian_arch_orbit.palette_wheel.preset.color_categories";
        };
        return Component.translatable("palette_editor.lorian_arch_orbit.layer.with_preset",
                level, Component.translatable(presetKey));
    }

    private static synchronized void close(boolean animate) {
        WheelLease previous = lease;
        lease = null;
        if (previous != null) {
            previous.close();
        }
        radial = null;
        activeLayer = null;
        SCROLL.reset();
        ClientInteractionRuntime.hud().hideNumeric(OWNER);
        if (animate) {
            ClientInteractionRuntime.hud().closeRadial(OWNER, ClientInteractionRuntime.nowMillis());
        } else {
            ClientInteractionRuntime.hud().hideRadial(OWNER);
        }
    }

    private static synchronized void revoked() {
        lease = null;
        radial = null;
        activeLayer = null;
        SCROLL.reset();
        ClientInteractionRuntime.hud().hideRadial(OWNER);
        ClientInteractionRuntime.hud().hideNumeric(OWNER);
    }

    private static RadialMenuSnapshot<RadialHudEntry> hudSnapshot(RadialMenuSnapshot<PaletteEntry> source) {
        List<RadialHudEntry> entries = source.entries().stream()
                .map(entry -> new RadialHudEntry(entry.stack.getHoverName(), entry.stack))
                .toList();
        return new RadialMenuSnapshot<>(entries, source.selectedIndex());
    }

    private static RadialAnimationMode animationMode() {
        return switch (ClientConfigRuntime.configManager().client().paletteAnimation()) {
            case CLOCKWISE -> RadialAnimationMode.CLOCKWISE;
            case EXPAND -> RadialAnimationMode.EXPAND;
            case OFF -> RadialAnimationMode.OFF;
        };
    }

    private record PaletteEntry(PaletteMember member, ItemStack stack) {
        private PaletteEntry {
            stack = stack.copy();
        }
    }

    private record ResolvedPalette(List<PaletteEntry> entries, int selectedIndex) {
        private ResolvedPalette {
            entries = List.copyOf(entries);
        }
    }
}
