package com.davidblackcn.lorianarchorbit.client.distance;

import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;

public final class DistanceModeScreen extends Screen {
    private static final List<DistanceMode> MODES = List.of(DistanceMode.NORMAL, DistanceMode.BOBBY, DistanceMode.VOXY);
    private final Screen parent;
    private final EnumMap<DistanceMode, Button> choices = new EnumMap<>(DistanceMode.class);
    private DistanceMode selected;
    private Button apply, cancel, back, exit;
    private int top, contentWidth;

    public static void register() {
        ClientGuiEvent.INIT_POST.register((screen, access) -> {
            if (screen instanceof TitleScreen || screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                if (DistanceModeRuntime.visible()) {
                    DistanceModeRuntime.refresh();
                    access.addRenderableWidget(new DistanceModeButton(screen));
                }
            }
        });
    }

    DistanceModeScreen(Screen parent) {
        super(text("title"));
        this.parent = parent;
        DistanceModeRuntime.refresh();
        DistanceMode pending = DistanceModeRuntime.pending();
        selected = pending != null ? pending : DistanceModeRuntime.configuredMode();
    }

    @Override
    protected void init() {
        // Leave space for the exit action without shifting the other controls after Apply.
        top = Math.max(4, Math.min((height - 190) / 2, height - 226));
        contentWidth = Math.min(248, width - 20);
        int x = (width - contentWidth) / 2;
        int y = top + 46;
        for (DistanceMode mode : MODES) {
            Button button = Button.builder(name(mode), b -> select(mode))
                    .bounds(x, y, contentWidth, 20)
                    .createNarration(label -> CommonComponents.joinForNarration(label.get(), description(mode)))
                    .build();
            button.active = DistanceModeRuntime.available(mode);
            if (!button.active) button.setTooltip(Tooltip.create(DistanceModeRuntime.unavailableReason(mode)));
            choices.put(mode, addRenderableWidget(button));
            y += 24;
        }
        apply = addRenderableWidget(Button.builder(text("apply"), b -> {
            if (selected == DistanceModeRuntime.configuredMode() && DistanceModeRuntime.canCancel()) {
                DistanceModeRuntime.cancelPending();
            } else {
                DistanceModeRuntime.apply(selected);
            }
            updateActions();
        }).pos(x, top + 170).build());
        cancel = addRenderableWidget(Button.builder(text("cancel_pending"), b -> {
            DistanceModeRuntime.cancelPending();
            select(DistanceModeRuntime.configuredMode());
        }).pos(x, top + 170).build());
        back = addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, b -> onClose()).pos(x, top + 170).build());
        Component exitLabel = parent instanceof PauseScreen
                ? CommonComponents.disconnectButtonLabel(minecraft.isLocalServer())
                : Component.translatable("menu.quit");
        exit = addRenderableWidget(Button.builder(exitLabel, b -> exitAfterChange())
                .bounds(x, top + 194, contentWidth, 20).build());
        select(selected);
    }

    private void select(DistanceMode mode) {
        selected = mode;
        choices.forEach((choice, button) -> button.setMessage(choice == selected
                ? text("selected", name(choice)).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD) : name(choice)));
        updateActions();
    }

    @Override
    public void tick() {
        updateActions();
    }

    private void updateActions() {
        DistanceMode pending = DistanceModeRuntime.pending();
        boolean busy = DistanceModeRuntime.busy();
        apply.active = !busy && selected != DistanceMode.CUSTOM && choices.get(selected).active
                && selected != (pending != null ? pending : DistanceModeRuntime.configuredMode());
        cancel.active = DistanceModeRuntime.canCancel();
        cancel.setVisible(cancel.active);
        exit.active = DistanceModeRuntime.canExit(selected, parent instanceof PauseScreen);
        exit.setVisible(exit.active);
        int column = cancel.active ? (contentWidth - 8) / 3 : (contentWidth - 4) / 2;
        apply.setWidth(column);
        cancel.setWidth(column);
        cancel.setX(apply.getX() + column + 4);
        back.setWidth(column);
        back.setX(apply.getX() + contentWidth - column);
    }

    private void exitAfterChange() {
        if (!DistanceModeRuntime.canExit(selected, parent instanceof PauseScreen)) return;
        if (parent instanceof PauseScreen) {
            if (minecraft.level == null) return;
            minecraft.getReportingContext().draftReportHandled(minecraft, this,
                    () -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE), true, Report::isUnreportableLater);
        } else if (minecraft.level == null) {
            minecraft.getReportingContext().draftReportHandled(minecraft, this, minecraft::stop, true);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int panelLeft = (width - Math.min(288, width - 20)) / 2 - 8;
        int panelBottom = (exit.active ? exit : back).getBottom() + 8;
        graphics.fill(panelLeft, top - 8, width - panelLeft, panelBottom, 0x90000000);
        super.extractRenderState(graphics);
        DistanceMode pending = DistanceModeRuntime.pending();
        graphics.centeredText(font, title, width / 2, top, 0xFFFFFFFF);
        graphics.centeredText(font, text("current", name(DistanceModeRuntime.current())), width / 2,
                top + (pending == null ? 23 : 17), 0xFFAAFFAA);
        if (pending != null) {
            graphics.centeredText(font, text("pending", name(pending)), width / 2, top + 29, 0xFFFFD580);
        }
        paragraph(graphics, description(selected), top + 120, 0xFFDDDDDD);
        paragraph(graphics, DistanceModeRuntime.status(), top + 144, 0xFFFFD580);
    }

    private void paragraph(GuiGraphicsExtractor graphics, Component message, int y, int color) {
        for (var line : font.split(message, Math.min(288, width - 20))) {
            graphics.centeredText(font, line, width / 2, y, color);
            y += font.lineHeight + 1;
        }
    }

    @Override
    public Component getNarrationMessage() {
        DistanceMode pending = DistanceModeRuntime.pending();
        return CommonComponents.joinForNarration(title, text("current", name(DistanceModeRuntime.current())),
                pending == null ? Component.empty() : text("pending", name(pending)), DistanceModeRuntime.status());
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }

    static MutableComponent text(String suffix, Object... arguments) {
        return Component.translatable("distance.lorian_arch_orbit." + suffix, arguments);
    }

    static Component name(DistanceMode mode) {
        return text("mode." + mode.name().toLowerCase(Locale.ROOT));
    }

    private static Component description(DistanceMode mode) {
        return text("description." + mode.name().toLowerCase(Locale.ROOT));
    }
}
