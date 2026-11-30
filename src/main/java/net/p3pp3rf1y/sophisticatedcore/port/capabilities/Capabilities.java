package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.energy.EnergyHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.EnergyHandlerStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FabricEnergyHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FabricFluidHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FabricItemHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.FluidHandlerStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.ItemHandlerStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid.FluidResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.PlayerInventoryWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.VanillaContainerWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.ContextItemAccess;
import team.reborn.energy.api.EnergyStorage;

/** The capabilities this mod uses, with the same names as NeoForge Capabilities. */
public final class Capabilities {
   private Capabilities() {
   }

   public static final class Item {
      public static final BlockCapability<ResourceHandler<ItemResource>> BLOCK = BlockCapability.create(
         ItemStorage.SIDED, ItemHandlerStorage::of, FabricItemHandler::of
      );
      public static final ItemCapability<ResourceHandler<ItemResource>> ITEM = ItemCapability.create(
         ItemStorage.ITEM, ItemHandlerStorage::of, ContextItemAccess::new
      );
      public static final EntityCapability<ResourceHandler<ItemResource>> ENTITY = new EntityCapability<>(Item::entityItems);

      private static ResourceHandler<ItemResource> entityItems(Entity entity) {
         if (entity instanceof Player player) {
            return PlayerInventoryWrapper.of(player);
         }

         if (entity instanceof AbstractVillager villager) {
            return VanillaContainerWrapper.of(villager.getInventory());
         }

         if (entity instanceof Container container) {
            return VanillaContainerWrapper.of(container);
         }

         // TODO(port): NeoForge also exposes horse inventories and the equipment slots of any LivingEntity here.
         return null;
      }
   }

   public static final class Energy {
      public static final BlockCapability<EnergyHandler> BLOCK = BlockCapability.create(
         EnergyStorage.SIDED, EnergyHandlerStorage::of, FabricEnergyHandler::of
      );
   }

   public static final class Fluid {
      public static final BlockCapability<ResourceHandler<FluidResource>> BLOCK = BlockCapability.create(
         FluidStorage.SIDED, FluidHandlerStorage::of, FabricFluidHandler::of
      );
   }
}
