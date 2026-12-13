package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyFabric;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
abstract class PlayerMovementMixin {
    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void sprintbridge$beforeLocalPlayerUpdate(CallbackInfo ci) {
        SpeedTellyFabric.beforePlayerMovement();
    }
}
