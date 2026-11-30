package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import org.jetbrains.annotations.Nullable;

/** Static replacements for NeoForge IEntityExtension / IItemStackExtension sophisticatedcore$getCapability. */
public final class CapabilityHelper {
   private CapabilityHelper() {
   }

   @Nullable
   public static <T> T sophisticatedcore$getCapability(Entity entity, EntityCapability<T> capability) {
      return capability.find(entity);
   }

   @Nullable
   public static <T> T sophisticatedcore$getCapability(Entity entity, EntityCapability<T> capability, @Nullable Object context) {
      return capability.find(entity);
   }

   @Nullable
   public static <T> T sophisticatedcore$getCapability(ItemStack stack, ItemCapability<T> capability, ItemAccess access) {
      return capability.find(stack, access);
   }
}
