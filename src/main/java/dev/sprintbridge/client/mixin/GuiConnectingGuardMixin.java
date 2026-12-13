package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.ServerPolicy;
import net.minecraft.client.multiplayer.GuiConnecting;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Marks the live GuiConnecting class as transformed by the server-protection
 * adapter. The guard checks this marker before enabling Speed Telly.
 */
@Mixin(GuiConnecting.class)
abstract class GuiConnectingGuardMixin implements ServerPolicy.GuardedConnection {
}
