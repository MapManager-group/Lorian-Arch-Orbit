package com.davidblackcn.lorianarchorbit.interaction;

/** Shared palette ring geometry, independent of Minecraft and of the active GUI scale. */
public record PaletteRadialLayout(int radius, int visibleCount) {
    // Includes the selected item's 14% emphasis (16 * 1.2 * 1.14 / 2).
    public static final int ITEM_HALF_SIZE = 11;
    // A 12-item ring keeps the target arrow clear of the center text.
    public static final int MINIMUM_RADIUS = 77;
    public static final int BASELINE_COUNT = 12;
    // Dense building rings trade icon separation for capacity; geometry is the only limit.
    public static final double SLOT_SPACING = 10.0;
    // Reserve a multi-line top HUD (e.g. Jade) without depending on another mod's layout API.
    public static final int TOP_HUD_SAFE_AREA = 48;
    // Lower cutoff moved down so the ring uses the same top-limited radius in both directions.
    public static final int BOTTOM_HUD_SAFE_AREA = 24;

    /** Smooth emphasis at the target slot; positional indices keep duplicate items independent. */
    public static float selectionScale(int sourceIndex, int selectedIndex, int count, double rotationRadians) {
        if (count <= 0) return 1;
        double step = Math.PI * 2 / count;
        double angle = step * (sourceIndex - selectedIndex) + rotationRadians;
        double distance = Math.abs(Math.IEEEremainder(angle, Math.PI * 2)) / step;
        if (distance >= 1) return 1;
        return (float) (1 + 0.14 * (1 + Math.cos(distance * Math.PI)) / 2);
    }

    public static PaletteRadialLayout calculate(int count, int maximumRadius) {
        if (count < 0 || maximumRadius < 0) throw new IllegalArgumentException("negative ring dimensions");
        int preferred = MINIMUM_RADIUS + (int) Math.round(Math.max(0, count - BASELINE_COUNT) * 1.8);
        int radius = Math.min(preferred, maximumRadius);
        int capacity = radius < SLOT_SPACING / 2 ? 1
                : Math.max(1, (int) Math.floor(Math.PI / Math.asin(SLOT_SPACING / (2 * radius))));
        return new PaletteRadialLayout(radius, Math.min(count, capacity));
    }

    public static PaletteRadialLayout hud(int count, int width, int height, double nativeGuiToCanvas) {
        int horizontal = width / 2 - ITEM_HALF_SIZE - HudLayout.DEFAULT_MARGIN;
        double hudScale = Math.max(1, nativeGuiToCanvas);
        int top = (int) Math.ceil(TOP_HUD_SAFE_AREA * hudScale);
        int bottom = (int) Math.ceil(BOTTOM_HUD_SAFE_AREA * hudScale);
        int vertical = Math.min(height / 2 - top, height - bottom - height / 2) - ITEM_HALF_SIZE;
        return calculate(count, Math.max(0, Math.min(horizontal, vertical)));
    }

    public static PaletteRadialLayout preview(int count, int width, int height) {
        return calculate(count, Math.max(0, Math.min(width / 2 - ITEM_HALF_SIZE - 6,
                height / 2 - ITEM_HALF_SIZE - 18)));
    }
}
