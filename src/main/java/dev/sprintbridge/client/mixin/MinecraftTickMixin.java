package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyFabric;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftTickMixin {
    @Inject(method = "runTick()V", at = @At("HEAD"))
    private void sprintbridge$tickStart(CallbackInfo ci) {
        SpeedTellyFabric.tickStart();
    }

    @Inject(method = "runTick()V", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/input/Keyboard;next()Z", shift = At.Shift.AFTER, remap = false))
    private void sprintbridge$keyboardEvent(CallbackInfo ci) {
        SpeedTellyFabric.keyboardEvent();
    }

    @Inject(method = "runTick()V", at = @At("RETURN"))
    private void sprintbridge$tickEnd(CallbackInfo ci) {
        SpeedTellyFabric.tickEnd();
    }
}
