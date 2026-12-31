package dev.noxa.client;

public enum Feature {
    HUD("HUD", true),
    FPS("FPS", true),
    COORDINATES("Coordinates", true),
    TOGGLE_SPRINT("Toggle Sprint", false),
    PING("Ping", true),
    CPS("CPS", true),
    KEYSTROKES("Keystrokes", true),
    ARMOR("Armor Status", true),
    CROSSHAIR("Glow Crosshair", false),
    RAINBOW("Rainbow Theme", false);

    public final String title;
    public final boolean defaultOn;

    Feature(String title, boolean defaultOn) {
        this.title = title;
        this.defaultOn = defaultOn;
    }
}
