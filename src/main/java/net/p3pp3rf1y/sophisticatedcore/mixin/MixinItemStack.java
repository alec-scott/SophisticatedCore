package net.p3pp3rf1y.sophisticatedcore.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.extension.IMaxStackSizeItem;
import org.spongepowered.asm.mixin.Mixin;

/**
 * NeoForge's ItemStack#getMaxStackSize asks the item (IItemExtension#getMaxStackSize(ItemStack)). Here getMaxStackSize is a default
 * method of ItemInstance, so ItemStack gets an override of it that does the same as the default except for items with IMaxStackSizeItem.
 */
@Mixin(ItemStack.class)
public abstract class MixinItemStack {
	public int getMaxStackSize() {
		ItemStack self = (ItemStack) (Object) this;
		if (self.getItem() instanceof IMaxStackSizeItem item) {
			return item.getMaxStackSize(self);
		}
		return self.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
	}
}
