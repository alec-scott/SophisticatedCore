package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid.FluidResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;

/** Conversions between this mod resources (items, mB) and Fabric variants (droplets). */
public final class FabricConversions {
   /** Fabric fluid amounts are droplets; there are 81 per mB (81000 per bucket). */
   public static final long DROPLETS_PER_MB = 81L;

   private FabricConversions() {
   }

   public static ItemVariant toVariant(ItemResource resource) {
      return resource.isEmpty() ? ItemVariant.blank() : ItemVariant.of(resource.getItem(), resource.getComponentsPatch());
   }

   public static ItemResource toResource(ItemVariant variant) {
      return variant.isBlank() ? ItemResource.EMPTY : ItemResource.of(variant.getItem(), variant.getComponentsPatch());
   }

   public static FluidVariant toVariant(FluidResource resource) {
      return resource.isEmpty() ? FluidVariant.blank() : FluidVariant.of(resource.getFluid(), resource.getComponentsPatch());
   }

   public static FluidResource toResource(FluidVariant variant) {
      return variant.isBlank() ? FluidResource.EMPTY : FluidResource.of(variant.getFluid(), variant.getComponentsPatch());
   }

   public static int saturate(long value) {
      return (int)Math.min(Integer.MAX_VALUE, Math.max(Integer.MIN_VALUE, value));
   }
}
