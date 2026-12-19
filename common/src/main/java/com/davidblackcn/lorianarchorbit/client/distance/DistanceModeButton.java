package com.davidblackcn.lorianarchorbit.client.distance;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.LinkedHashSet;

final class DistanceModeButton extends Button {
    private static final int SIZE = 20;
    private static final int GAP = 4;
    // ItemStack components are not bound yet when opening the title screen.
    private static final Identifier ICON = Identifier.withDefaultNamespace("textures/item/spyglass.png");
    private final Screen parent;
    private DistanceMode displayedMode;
    private int childCount;

    DistanceModeButton(Screen parent) {
        super(0, 0, SIZE, SIZE, DistanceModeScreen.text("title"),
                button -> Minecraft.getInstance().setScreenAndShow(new DistanceModeScreen(parent)), DEFAULT_NARRATION);
        this.parent = parent;
        positionInFreeSlot();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick) {
        // Other mods can add controls after our screen init listener.
        if (childCount != parent.children().size() && !positionInFreeSlot()) {
            visible = false;
            return;
        }
        DistanceMode current = DistanceModeRuntime.current();
        if (current != displayedMode) {
            displayedMode = current;
            var detail = DistanceModeScreen.text("current", DistanceModeScreen.name(current));
            setTooltip(Tooltip.create(CommonComponents.joinLines(getMessage(), detail), detail));
        }
        extractDefaultSprite(graphics);
        graphics.blit(RenderPipelines.GUI_TEXTURED, ICON, getX() + 2, getY() + 2, 0, 0, 16, 16, 16, 16);
    }

    private boolean positionInFreeSlot() {
        childCount = parent.children().size();
        String anchor = parent instanceof TitleScreen ? "menu.multiplayer" : "menu.options";
        var rows = new LinkedHashSet<Integer>();
        for (var child : parent.children()) {
            if (!(child instanceof Button button) || !button.visible || button.getHeight() != SIZE
                    || button.getWidth() <= SIZE) continue;
            if (button.getMessage().getContents() instanceof TranslatableContents label && anchor.equals(label.getKey())) {
                rows.addFirst(button.getY());
            } else {
                rows.add(button.getY());
            }
        }

        // The pause menu can split a row across two buttons. Keep both halves intact.
        for (int y : rows) {
            int left = parent.width;
            int right = 0;
            for (var child : parent.children()) {
                if (child instanceof Button button && button != this && button.visible && button.getY() == y) {
                    left = Math.min(left, button.getX());
                    right = Math.max(right, button.getRight());
                }
            }
            if (tryPosition(right + GAP, y) || tryPosition(left - GAP - SIZE, y)) return true;
        }
        // A custom menu can occupy both sides. Stay attached to its button group.
        int center = (parent.width - SIZE) / 2;
        return !rows.isEmpty() && (tryPosition(center, Collections.max(rows) + SIZE + GAP)
                || tryPosition(center, Collections.min(rows) - SIZE - GAP));
    }

    private boolean tryPosition(int x, int y) {
        if (x < 0 || x + SIZE > parent.width || y < 0 || y + SIZE > parent.height) return false;
        var bounds = new ScreenRectangle(x - 2, y - 2, SIZE + 4, SIZE + 4);
        for (var child : parent.children()) {
            if (child != this && child instanceof AbstractWidget widget && widget.visible
                    && widget.getRectangle().intersects(bounds)) return false;
        }
        setPosition(x, y);
        return true;
    }
}
