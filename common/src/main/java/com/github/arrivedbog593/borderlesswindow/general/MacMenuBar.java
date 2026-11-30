package com.github.arrivedbog593.borderlesswindow.general;

import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import org.lwjgl.system.JNI;
import org.lwjgl.system.macosx.ObjCRuntime;
import org.slf4j.Logger;

/**
 * Hides the macOS menu bar and Dock while the game is in Borderless.
 * <p>
 * On macOS both are drawn above every normal window, so an undecorated
 * window the size of the screen still had the menu bar over its top rows
 * (and the Dock over its bottom, unless set to hide). Exclusive Fullscreen
 * does not have the problem: GLFW raises that window above the menu bar.
 * Borderless stays a normal window on purpose, so instead the app asks
 * macOS to hide them, through NSApplication's presentation options: the
 * same thing games and video players do for a fullscreen-like window.
 * <p>
 * The options only hold while the game is the active app: Cmd+Tab to
 * another app and macOS shows its menu bar and the Dock again, then hides
 * them when the game comes back. Nothing here runs on other systems.
 */
public final class MacMenuBar {

    private static final Logger LOGGER = LogUtils.getLogger();

    // NSApplicationPresentationOptions. Hiding the menu bar requires
    // hiding the Dock too, and neither can be combined with its auto-hide
    // counterpart. macOS answers an invalid combination with an Objective-C
    // exception, which the catch below cannot stop: it ends the game. So
    // the auto-hide bits are cleared from the previous options first.
    private static final long AUTO_HIDE_DOCK = 1L;
    private static final long HIDE_DOCK = 1L << 1;
    private static final long AUTO_HIDE_MENU_BAR = 1L << 2;
    private static final long HIDE_MENU_BAR = 1L << 3;

    // The options the game had before Borderless, put back on the way out.
    private static long previousOptions;
    private static boolean hidden;
    private static boolean failed;

    private MacMenuBar() {
    }

    public static void hide() {
        if (hidden || !isMac()) {
            return;
        }
        try {
            long app = sharedApplication();
            previousOptions = send(app, "presentationOptions");
            long kept = previousOptions & ~(AUTO_HIDE_DOCK | AUTO_HIDE_MENU_BAR);
            setOptions(app, kept | HIDE_DOCK | HIDE_MENU_BAR);
            hidden = true;
        } catch (Throwable t) {
            fail(t);
        }
    }

    public static void restore() {
        if (!hidden) {
            return;
        }
        hidden = false;
        try {
            setOptions(sharedApplication(), previousOptions);
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static boolean isMac() {
        return !failed && Util.getPlatform() == Util.OS.OSX;
    }

    private static long sharedApplication() {
        return send(ObjCRuntime.objc_getClass("NSApplication"), "sharedApplication");
    }

    // [receiver selector], for selectors that take no argument and return
    // an object or an integer.
    private static long send(long receiver, String selector) {
        return JNI.invokePPP(receiver, ObjCRuntime.sel_getUid(selector), msgSend());
    }

    private static void setOptions(long app, long options) {
        JNI.invokePPNV(app, ObjCRuntime.sel_getUid("setPresentationOptions:"), options, msgSend());
    }

    private static long msgSend() {
        return ObjCRuntime.getLibrary().getFunctionAddress("objc_msgSend");
    }

    // Borderless still works without it, with the menu bar on top, so a
    // failure on the Java side (a missing class or function) is logged once
    // and the menu bar is left alone from then on.
    private static void fail(Throwable t) {
        failed = true;
        hidden = false;
        LOGGER.warn("Could not hide the macOS menu bar in Borderless", t);
    }
}
