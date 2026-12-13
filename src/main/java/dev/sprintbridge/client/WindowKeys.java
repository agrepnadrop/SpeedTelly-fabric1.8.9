package dev.sprintbridge.client;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * Key state adapter for clients which expose the legacy LWJGL2 Keyboard API
 * through a compatibility layer (including OneClient's LWJGL3 window).
 *
 * Do not reflect into Display.display_impl: that implementation detail exists
 * only in the native LWJGL2 Display backend and is absent on GLFW/LWJGL3.
 */
final class WindowKeys {
    static boolean hardwareDown(int code) {
        return Keyboard.isCreated()
                && code > 0
                && code < Keyboard.KEYBOARD_SIZE
                && Keyboard.isKeyDown(code);
    }

    static void send(int code, boolean down) {
        if (code <= 0 || code >= Keyboard.KEYBOARD_SIZE) return;
        KeyBinding.setKeyBindState(code, down);
        if (down) KeyBinding.onTick(code);
    }

    private WindowKeys() {}
}
