package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.ServerJoinGuard;
import dev.sprintbridge.client.ServerPolicy;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies the server policy before GuiConnecting starts its asynchronous
 * connector thread. Injecting into connect(), rather than the constructor,
 * keeps the cancellation point safe across Mixin implementations.
 */
@Mixin(GuiConnecting.class)
abstract class GuiConnectingMixin implements ServerPolicy.GuardedConnection {
    @Shadow
    @Final
    private GuiScreen previousGuiScreen;

    @Inject(method = "connect(Ljava/lang/String;I)V", at = @At("HEAD"), cancellable = true)
    private void sprintbridge$guardServer(String host, int port, CallbackInfo ci) {
        if (ServerJoinGuard.deny(this, previousGuiScreen, host + ":" + port)) {
            ci.cancel();
        }
    }
}
