package net.p3pp3rf1y.sophisticatedcore.port.util;

import net.minecraft.world.inventory.Slot;

/**
 * NeoForge adds Slot#isSameInventory to vanilla slots. Vanilla Slot cannot get that method here, so slots that need it implement this
 * interface and callers use {@link #isSameInventory(Slot, Slot)}.
 */
public interface IIdentifiedInventorySlot {
	boolean isSameInventory(Slot other);

	static boolean isSameInventory(Slot slot, Slot other) {
		if (slot instanceof IIdentifiedInventorySlot identified) {
			return identified.isSameInventory(other);
		}
		return slot.container == other.container;
	}
}
