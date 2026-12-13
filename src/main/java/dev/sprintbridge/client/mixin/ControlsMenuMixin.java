package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiControls.class)
abstract class ControlsMenuMixin {
    @Shadow public List<GuiButton> buttonList;

    @Inject(method = "initGui()V", at = @At("TAIL"))
    private void sprintbridge$addSettingsButton(CallbackInfo ci) {
        buttonList.add(new GuiButton(1628, 3, 3, 20, 16, "ST"));
    }

    @Inject(method = "actionPerformed(Lnet/minecraft/client/gui/GuiButton;)V", at = @At("HEAD"), cancellable = true)
    private void sprintbridge$openSettings(GuiButton button, CallbackInfo ci) {
        if (button != null && button.id == 1628) {
            Minecraft.getMinecraft().displayGuiScreen(new SpeedTellyScreen((GuiScreen) (Object) this));
            ci.cancel();
        }
    }
}
