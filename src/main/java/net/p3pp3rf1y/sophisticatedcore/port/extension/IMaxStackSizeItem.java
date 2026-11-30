package net.p3pp3rf1y.sophisticatedcore.port.extension;

import net.minecraft.world.item.ItemStack;

/**
 * NeoForge IItemExtension#getMaxStackSize(ItemStack). Not injected into Item (other mods inject the same name): items that need a per stack
 * limit implement this interface and MixinItemStack applies it in ItemStack#getMaxStackSize.
 */
public interface IMaxStackSizeItem {
	int getMaxStackSize(ItemStack stack);
}
