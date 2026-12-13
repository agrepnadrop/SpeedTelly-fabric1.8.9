package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyFabric;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
    @Inject(method = "updateCameraAndRender(FJ)V", at = @At("HEAD"))
    private void sprintbridge$frame(float partialTicks, long nanoTime, CallbackInfo ci) {
        SpeedTellyFabric.frame(partialTicks);
    }
}
