package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyScreen;
import dev.sprintbridge.client.SpeedTellyFabric;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(GuiControls.class)
abstract class ControlsMenuMixin {
    @Inject(method = "initGui()V", at = @At("TAIL"))
    private void sprintbridge$addSettingsButton(CallbackInfo ci) {
        ((GuiScreenAccessor) (Object) this).sprintbridge$getButtonList().add(new GuiButton(1628, 3, 3, 20, 16, "ST"));
    }

    @Inject(method = "keyTyped(CI)V", at = @At("TAIL"))
    private void sprintbridge$saveKeybindAfterRebind(char typedChar, int keyCode, CallbackInfo ci) {
        SpeedTellyFabric.saveKeybindings();
    }

    @Inject(method = "actionPerformed(Lnet/minecraft/client/gui/GuiButton;)V", at = @At("HEAD"), cancellable = true)
    private void sprintbridge$openSettings(GuiButton button, CallbackInfo ci) {
        if (button != null && button.id == 1628) {
            Minecraft.getMinecraft().displayGuiScreen(new SpeedTellyScreen((GuiScreen) (Object) this));
            ci.cancel();
        }
    }
}
