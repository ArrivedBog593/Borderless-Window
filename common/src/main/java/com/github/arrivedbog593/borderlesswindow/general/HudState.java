package com.github.arrivedbog593.borderlesswindow.general;

import com.github.arrivedbog593.borderlesswindow.config.BorderlessConfigFile;

/**
 * HUD toggles.
 * <p>
 * Held item name: what vanilla
 * shows above the hotbar for a couple of seconds after switching slots
 * (OptiFine's "Held Item Tooltips"). Each loader draws it its own way:
 * GuiMixin hides it on Fabric, and BorderlessWindowNeoForge cancels
 * NeoForge's SELECTED_ITEM_NAME HUD layer. true = shown (vanilla, the
 * default).
 * <p>
 * Transparent chat: no dark background behind the chat messages nor the
 * box they are typed in. Minecraft's own Text Background Opacity does the
 * first alone at 0%, and reaches the second only along with subtitles and
 * other texts; this leaves that setting as it is. false = vanilla, the
 * default. See ChatComponentMixin and ChatScreenMixin.
 * <p>
 * The setters persist immediately;
 * init() is the only entry that does not save.
 */
public final class HudState {

    private static boolean heldItemName = true;
    private static boolean chatTransparent = false;

    private HudState() {
    }

    /** Called once at startup with the values loaded from disk. */
    public static void init(boolean loadedHeldItemName, boolean loadedChatTransparent) {
        heldItemName = loadedHeldItemName;
        chatTransparent = loadedChatTransparent;
    }

    public static boolean isHeldItemNameEnabled() {
        return heldItemName;
    }

    public static void setHeldItemNameEnabled(boolean enabled) {
        heldItemName = enabled;
        BorderlessConfigFile.saveCurrent();
    }

    public static boolean isChatTransparent() {
        return chatTransparent;
    }

    public static void setChatTransparent(boolean transparent) {
        chatTransparent = transparent;
        BorderlessConfigFile.saveCurrent();
    }
}
