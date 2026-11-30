package net.p3pp3rf1y.sophisticatedcore.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.p3pp3rf1y.sophisticatedcore.port.client.ClientPortEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge posts ContainerScreenEvent.Render.Foreground right after the labels of the container screen are extracted. */
@Mixin(AbstractContainerScreen.class)
public abstract class MixinAbstractContainerScreen {
	@Inject(method = "extractContents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V", shift = At.Shift.AFTER))
	private void sophisticatedcore$afterLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		ClientPortEvents.CONTAINER_SCREEN_FOREGROUND.invoker().onForeground((AbstractContainerScreen<?>) (Object) this, graphics, mouseX, mouseY);
	}
}
