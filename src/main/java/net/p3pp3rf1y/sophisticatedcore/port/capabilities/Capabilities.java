package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.CombinedResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.energy.EnergyHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.ContextItemAccess;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.EnergyHandlerStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FabricEnergyHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FabricFluidHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FabricItemHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FluidHandlerStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.ItemHandlerStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid.FluidResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.LivingEntityEquipmentWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.PlayerInventoryWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.VanillaContainerWrapper;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/** The capabilities, with the same names as NeoForge Capabilities. */
public final class Capabilities {
	private Capabilities() {
	}

	public static final class Item {
		public static final BlockCapability<ResourceHandler<ItemResource>, @Nullable Direction> BLOCK = BlockCapability.createSided(ItemStorage.SIDED,
				ItemHandlerStorage::of, FabricItemHandler::of);
		public static final ItemCapability<ResourceHandler<ItemResource>, ItemAccess> ITEM = ItemCapability.create(ItemStorage.ITEM, ItemHandlerStorage::of,
				FabricItemHandler::of, ContextItemAccess::new);
		public static final EntityCapability<ResourceHandler<ItemResource>, @Nullable Void> ENTITY = new EntityCapability<>((entity, ctx) -> entityItems(entity));

		private Item() {
		}

		@Nullable
		private static ResourceHandler<ItemResource> entityItems(Entity entity) {
			if (entity instanceof Player player) {
				return PlayerInventoryWrapper.of(player);
			}

			if (entity instanceof Container container) {
				return VanillaContainerWrapper.of(container);
			}

			// same as NeoForge CapabilityHooks: horses expose their inventory, any other living entity its hands and armor slots
			if (entity instanceof AbstractHorse horse) {
				return VanillaContainerWrapper.of(horse.inventory);
			}
			if (entity instanceof LivingEntity livingEntity) {
				return new CombinedResourceHandler<>(LivingEntityEquipmentWrapper.of(livingEntity, EquipmentSlot.Type.HAND),
						LivingEntityEquipmentWrapper.of(livingEntity, EquipmentSlot.Type.HUMANOID_ARMOR));
			}
			return null;
		}
	}

	public static final class Energy {
		public static final BlockCapability<EnergyHandler, @Nullable Direction> BLOCK = BlockCapability.createSided(EnergyStorage.SIDED, EnergyHandlerStorage::of,
				FabricEnergyHandler::of);
		public static final ItemCapability<EnergyHandler, ItemAccess> ITEM = ItemCapability.create(EnergyStorage.ITEM, EnergyHandlerStorage::of,
				FabricEnergyHandler::of, ContextItemAccess::new);

		private Energy() {
		}
	}

	public static final class Fluid {
		public static final BlockCapability<ResourceHandler<FluidResource>, @Nullable Direction> BLOCK = BlockCapability.createSided(FluidStorage.SIDED,
				FluidHandlerStorage::of, FabricFluidHandler::of);
		public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM = ItemCapability.create(FluidStorage.ITEM, FluidHandlerStorage::of,
				FabricFluidHandler::of, ContextItemAccess::new);

		private Fluid() {
		}
	}
}
