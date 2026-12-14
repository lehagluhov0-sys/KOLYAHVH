package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Displays the sender's player skin beside chat messages.
 * Adapted from the ZeroVisual 1.21.4 implementation to the EnoughVisuals
 * module framework and existing custom chat renderer.
 */
@Register(
        name = "Chat Heads",
        id = "chat_heads",
        description = "Показывает головы авторов рядом с сообщениями в чате",
        category = Category.VISUAL
)
public final class ChatHeads extends Module {
    public static final int OFFSET = 10;
    private static final int MAX_NAME_POSITION = 40;
    private static ChatHeads INSTANCE;

    private final Map<ChatHudLine.Visible, Head> heads =
            Collections.synchronizedMap(new WeakHashMap<>());
    private SkinTextures pending;

    private record Head(SkinTextures skin, boolean first) {
    }

    public ChatHeads() {
        INSTANCE = this;
        setEnabledSilent(true);
    }

    public static ChatHeads getInstance() {
        return INSTANCE;
    }

    public void beginMessage(Text content) {
        pending = isEnabled() ? findSender(content.getString()) : null;
    }

    public int wrapWidth(int width) {
        return pending != null ? Math.max(1, width - OFFSET) : width;
    }

    public void endMessage(List<ChatHudLine.Visible> visible, int count) {
        if (pending == null) {
            return;
        }

        count = Math.min(count, visible.size());
        for (int i = 0; i < count; i++) {
            heads.put(visible.get(i), new Head(pending, i == count - 1));
        }
        pending = null;
    }

    public int drawHead(DrawContext context, ChatHudLine.Visible line, int y, int color) {
        if (!isEnabled() || line == null) {
            return 0;
        }

        Head head = heads.get(line);
        if (head == null) {
            return 0;
        }

        if (head.first()) {
            int alpha = (color >>> 24) & 0xFF;
            PlayerSkinDrawer.draw(
                    context,
                    head.skin(),
                    0,
                    y,
                    8,
                    (Math.max(alpha, 4) << 24) | 0xFFFFFF
            );
        }
        return OFFSET;
    }

    private SkinTextures findSender(String message) {
        ClientPlayNetworkHandler network = mc.getNetworkHandler();
        if (network == null) {
            return null;
        }

        PlayerListEntry best = null;
        int bestIndex = Integer.MAX_VALUE;
        for (PlayerListEntry entry : network.getPlayerList()) {
            String name = entry.getProfile().getName();
            int index = indexOfWord(message, name);
            if (index >= 0 && index < bestIndex && index <= MAX_NAME_POSITION) {
                best = entry;
                bestIndex = index;
            }
        }

        return best != null ? best.getSkinTextures() : null;
    }

    private static int indexOfWord(String text, String name) {
        int from = 0;
        while (true) {
            int index = text.indexOf(name, from);
            if (index < 0) {
                return -1;
            }

            int end = index + name.length();
            boolean startOk = index == 0 || !isNameChar(text.charAt(index - 1));
            boolean endOk = end == text.length() || !isNameChar(text.charAt(end));
            if (startOk && endOk) {
                return index;
            }
            from = index + 1;
        }
    }

    private static boolean isNameChar(char c) {
        return c == '_' || Character.isLetterOrDigit(c);
    }

    @Override
    protected void onDisable() {
        pending = null;
        heads.clear();
    }
}
