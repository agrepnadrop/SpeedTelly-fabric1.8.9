package dev.sprintbridge.client;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ChatComponentText;

/** Fabric adapter for the original fail-closed server-join policy. */
public final class ServerJoinGuard {
    private static final boolean READY = ServerPolicy.verified(GuiConnecting.class);
    private static final Map<Object, GuiScreen> REJECTIONS = new WeakHashMap<Object, GuiScreen>();
    private static String lastAddress;
    private static boolean restricted;
    private static Object warned;

    private ServerJoinGuard() {}

    /** Called from each GuiConnecting constructor before its connector thread starts. */
    public static synchronized boolean deny(Object connection, Object parent, Object target) {
        String address = target instanceof ServerData
                ? ((ServerData) target).serverIP
                : (target instanceof String ? (String) target : null);
        if (!ServerPolicy.blocked(address)) return false;
        REJECTIONS.put(connection, new GuiDisconnected((GuiScreen) parent,
                "connect.failed", new ChatComponentText(ServerPolicy.BLOCKED)));
        return true;
    }

    /** Called from Minecraft.displayGuiScreen to replace the cancelled connection screen. */
    public static synchronized GuiScreen takeRejection(Object screen) {
        return REJECTIONS.remove(screen);
    }

    static boolean allowed(Minecraft mc) {
        ServerData info = mc.getCurrentServerData();
        String address = info == null ? null : info.serverIP;
        if (!java.util.Objects.equals(lastAddress, address)) {
            lastAddress = address;
            restricted = ServerPolicy.blocked(address);
        }
        return READY && !restricted;
    }

    static void checkSession() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            warned = null;
            return;
        }
        if (allowed(mc) || warned == mc.thePlayer) return;
        warned = mc.thePlayer;
        if (restricted && mc.getNetHandler() != null) {
            mc.getNetHandler().getNetworkManager().closeChannel(new ChatComponentText(ServerPolicy.BLOCKED));
        } else {
            mc.thePlayer.addChatMessage(new ChatComponentText(ServerPolicy.INVALID));
        }
    }
}
