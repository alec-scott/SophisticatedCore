package net.p3pp3rf1y.sophisticatedcore.mixin;

import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.extension.IMaxStackSizeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge's ItemStack#getMaxStackSize asks the item (IItemExtension#getMaxStackSize(ItemStack)). */
@Mixin(ItemStack.class)
public abstract class MixinItemStack {
	@Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
	private void sophisticatedcore$itemMaxStackSize(CallbackInfoReturnable<Integer> cir) {
		ItemStack self = (ItemStack) (Object) this;
		if (self.getItem() instanceof IMaxStackSizeItem item) {
			cir.setReturnValue(item.getMaxStackSize(self));
		}
	}
}
