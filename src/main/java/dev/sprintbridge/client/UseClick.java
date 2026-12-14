package dev.sprintbridge.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import com.sun.jna.platform.win32.User32;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.LWJGLUtil;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

final class UseClick {
    private static String blocker;
    private static boolean pressed;
    private static long releaseAt;
    private static boolean bindingPulse;
    private static int pulseCode;
    // Rolling one-second cap. This limits the module's synthetic Use events only;
    // normal physical clicks remain entirely vanilla-controlled.
    private static final long[] CLICK_TIMES = new long[20];
    private static int clickHead, clickCount;

    static String lastBlocker() { return blocker; }

    private static boolean rateSlotAvailable(long now) {
        while (clickCount > 0 && now - CLICK_TIMES[clickHead] >= 1000000000L) {
            clickHead = (clickHead + 1) % CLICK_TIMES.length;
            clickCount--;
        }
        int limit = SpeedTellyControls.maxCps();
        if (clickCount >= limit) {
            blocker = "Configured assisted-click cap reached (" + limit + " CPS)";
            return false;
        }
        return true;
    }

    private static void recordPress(long now) {
        int tail = (clickHead + clickCount) % CLICK_TIMES.length;
        CLICK_TIMES[tail] = now;
        clickCount++;
        blocker = null;
    }

    /** Queue the extra vanilla key edge used by the late-click path, under the same CPS ceiling. */
    static boolean queueAdditionalPress(Minecraft mc) {
        KeyBinding key = mc.gameSettings.keyBindUseItem;
        int code = key.getKeyCode();
        if (!mc.inGameHasFocus || mc.currentScreen != null || code == 0) {
            blocker = "Use binding unavailable";
            return false;
        }
        long now = System.nanoTime();
        if (!rateSlotAvailable(now)) return false;
        KeyBinding.onTick(code);
        recordPress(now);
        return true;
    }

    static boolean press(Minecraft mc) {
        release(mc);
        KeyBinding key=mc.gameSettings.keyBindUseItem;
        int code=key.getKeyCode();
        if (!mc.inGameHasFocus || mc.currentScreen!=null || code==0 || pressed || key.isKeyDown()) {
            blocker="Use binding unavailable or held";
            return false;
        }

        long now = System.nanoTime();
        if (code>=0) {
            if (!rateSlotAvailable(now)) return false;
            KeyBinding.onTick(code);
            recordPress(now);
            return true;
        }

        int button=code+100;
        if (button<0 || button>=Mouse.getButtonCount() || Mouse.isButtonDown(button)) {
            blocker="Mouse binding unavailable or physically held";
            return false;
        }
        boolean windows=LWJGLUtil.getPlatform()==LWJGLUtil.PLATFORM_WINDOWS && button==1;
        if (windows && WindowButton.physicallyDown()) { blocker="Physical right mouse button held"; return false; }
        if (!rateSlotAvailable(now)) return false;

        // Fabric starts the 12 ms pulse before the window delivers the button event.
        releaseAt=now+12000000L;
        bindingPulse=!(windows && WindowButton.send(true));
        if (bindingPulse) {
            KeyBinding.setKeyBindState(code,true);
            KeyBinding.onTick(code);
        }
        pulseCode=code;
        pressed=true;
        recordPress(now);
        return true;
    }

    static void release(Minecraft mc) {
        if (!pressed) return;
        if (bindingPulse) {
            KeyBinding.setKeyBindState(pulseCode,Mouse.isButtonDown(pulseCode+100));
        } else {
            if (WindowButton.physicallyDown()) return;
            WindowButton.send(false);
            // LWJGL has accepted the release but runTick may not have drained
            // it yet. Clear only our owned level so adjacent tick presses work.
            KeyBinding.setKeyBindState(pulseCode,false);
        }
        pressed=false;
    }

    static void update(Minecraft mc) {
        if (pressed && (System.nanoTime()>=releaseAt || !mc.inGameHasFocus || mc.currentScreen!=null)) release(mc);
    }

    private static final class WindowButton {
        private static final Object display;
        private static final Method hwnd, message;
        static {
            Object d=null;
            Method h=null,m=null;
            try {
                Field impl=Display.class.getDeclaredField("display_impl");
                impl.setAccessible(true);
                d=impl.get(null);
                h=d.getClass().getDeclaredMethod("getHwnd");
                m=d.getClass().getDeclaredMethod("sendMessage",long.class,long.class,long.class,long.class);
                h.setAccessible(true);
                m.setAccessible(true);
            } catch (ReflectiveOperationException | SecurityException ex) { h=null; m=null; }
            display=d; hwnd=h; message=m;
        }
        static boolean physicallyDown() { return User32.INSTANCE.GetAsyncKeyState(2)<0; }
        static boolean send(boolean down) {
            if (hwnd==null || message==null || !Display.isCreated()) return false;
            try {
                long handle=(Long)hwnd.invoke(display);
                if (handle==0) return false;
                long pos=((long)(Display.getHeight()-1-Mouse.getY())&65535L)<<16 | (Mouse.getX()&65535L);
                message.invoke(null,handle,down?0x204L:0x205L,down?2L:0L,pos);
                Mouse.poll();
                return true;
            } catch (ReflectiveOperationException ex) { throw new IllegalStateException("Could not deliver local Use input",ex); }
        }
    }
    private UseClick() {}
}
