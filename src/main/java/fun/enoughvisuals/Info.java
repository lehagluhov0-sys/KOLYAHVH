package fun.enoughvisuals;

/**
 * KOLYA CLIENT identity constants.
 *
 * The original package namespace is retained for compatibility with the
 * upstream EnoughVisuals source while the visible client identity is rebranded.
 */
public final class Info {
    public static final String MOD_ID = "kolya_client";
    public static final String NAME = "KOLYA CLIENT";
    public static final String DISPLAY_NAME = "KOLYA CLIENT";
    public static final String VERSION = "0.1.0";
    public static final String MINECRAFT_VERSION = "1.21.4";
    public static final String WINDOW_TITLE = DISPLAY_NAME + " " + VERSION;
    public static final String DESCRIPTION = NAME + " - " + MINECRAFT_VERSION;
    public static final String CHAT_PREFIX = NAME + " » ";

    private Info() {
    }
}
