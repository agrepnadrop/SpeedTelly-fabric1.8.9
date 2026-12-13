package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.ServerJoinGuard;
import dev.sprintbridge.client.ServerPolicy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mirrors the original Forge transformer: guard both constructors before thread startup. */
@Mixin(GuiConnecting.class)
abstract class GuiConnectingMixin implements ServerPolicy.GuardedConnection {
    @Inject(method = "<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ServerData;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;<init>()V", opcode = Opcodes.INVOKESPECIAL, shift = At.Shift.AFTER),
            cancellable = true)
    private void sprintbridge$guardServerData(GuiScreen parent, Minecraft minecraft, ServerData server,
                                               CallbackInfo ci) {
        if (ServerJoinGuard.deny(this, parent, server)) ci.cancel();
    }

    @Inject(method = "<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Ljava/lang/String;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;<init>()V", opcode = Opcodes.INVOKESPECIAL, shift = At.Shift.AFTER),
            cancellable = true)
    private void sprintbridge$guardAddress(GuiScreen parent, Minecraft minecraft, String host, int port,
                                            CallbackInfo ci) {
        if (ServerJoinGuard.deny(this, parent, host + ":" + port)) ci.cancel();
    }
}
