package net.p3pp3rf1y.sophisticatedcore.compat.trinkets;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.CombinedResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.EmptyResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.VanillaContainerWrapper;
import net.p3pp3rf1y.sophisticatedcore.util.InventoryHelper;

import java.util.ArrayList;
import java.util.List;

/** Trinkets Updated (eu.pb4.trinkets) replaces Curios and Accessories: all equipped trinket slots count as player inventory and as equipment inventory. */
public class TrinketsCompat implements ICompat {
	@Override
	public void setup() {
		InventoryHelper.registerPlayerInventoryProvider(TrinketsCompat::getTrinketsHandler);
		InventoryHelper.registerEquipmentInventoryProvider(TrinketsCompat::getTrinketsHandler);
	}

	private static ResourceHandler<ItemResource> getTrinketsHandler(Player player) {
		TrinketAttachment attachment = TrinketsApi.getAttachment(player);
		if (attachment == null) {
			return EmptyResourceHandler.instance();
		}

		List<ResourceHandler<ItemResource>> handlers = new ArrayList<>();
		for (TrinketInventory inventory : attachment.getInventories().values()) {
			handlers.add(VanillaContainerWrapper.of(inventory));
		}
		return handlers.isEmpty() ? EmptyResourceHandler.instance() : new CombinedResourceHandler<>(handlers);
	}
}
