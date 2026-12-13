package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.ServerJoinGuard;
import dev.sprintbridge.client.SpeedTellyFabric;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftLifecycleMixin {
    @Inject(method = "startGame()V", at = @At("RETURN"))
    private void sprintbridge$initializeAfterGameSettings(CallbackInfo ci) {
        SpeedTellyFabric.onGameReady();
    }

    /** Replaces a cancelled GuiConnecting instance with the exact rejection screen. */
    @Inject(method = "displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V", at = @At("HEAD"), cancellable = true)
    private void sprintbridge$replaceRejectedConnection(GuiScreen screen, CallbackInfo ci) {
        GuiScreen rejection = ServerJoinGuard.takeRejection(screen);
        if (rejection != null) {
            ((Minecraft) (Object) this).displayGuiScreen(rejection);
            ci.cancel();
        }
    }
}
