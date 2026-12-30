package com.github.arrivedbog593.borderlesswindow.fps;

/**
 * Where on the screen the FPS overlay is drawn. FpsOverlay anchors it with
 * these two: text grows downward from the top and upward from the bottom,
 * and the horizontal share places it at the left (0), center or right (1).
 * There is no bottom center: the hotbar is there.
 */
public enum FpsOverlayPosition {
    TOP_LEFT("borderlesswindow.fps_overlay_position.top_left", true, 0.0F),
    TOP_CENTER("borderlesswindow.fps_overlay_position.top_center", true, 0.5F),
    TOP_RIGHT("borderlesswindow.fps_overlay_position.top_right", true, 1.0F),
    BOTTOM_LEFT("borderlesswindow.fps_overlay_position.bottom_left", false, 0.0F),
    BOTTOM_RIGHT("borderlesswindow.fps_overlay_position.bottom_right", false, 1.0F);

    private final String translationKey;
    private final boolean top;
    private final float horizontal;

    FpsOverlayPosition(String translationKey, boolean top, float horizontal) {
        this.translationKey = translationKey;
        this.top = top;
        this.horizontal = horizontal;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public boolean isTop() {
        return top;
    }

    /** Share of the free width left of the text: 0, 0.5 or 1. */
    public float getHorizontal() {
        return horizontal;
    }
}
