package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import java.util.Iterator;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid.FluidResource;

/** Exposes a ResourceHandler of fluids (mB) as a Fabric fluid Storage (droplets, 81 per mB). */
public final class FluidHandlerStorage implements Storage<FluidVariant> {
   private static final long D = FabricConversions.DROPLETS_PER_MB;
   private final ResourceHandler<FluidResource> handler;

   private FluidHandlerStorage(ResourceHandler<FluidResource> handler) {
      this.handler = handler;
   }

   public static Storage<FluidVariant> of(ResourceHandler<FluidResource> handler) {
      if (handler instanceof FabricFluidHandler wrapped) {
         return wrapped.storage();
      }

      return new FluidHandlerStorage(handler);
   }

   public ResourceHandler<FluidResource> handler() {
      return this.handler;
   }

   private static net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext wrap(TransactionContext tx) {
      return net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(tx);
   }

   @Override
   public long insert(FluidVariant variant, long maxAmount, TransactionContext transaction) {
      long mb = maxAmount / D;
      if (variant.isBlank() || mb <= 0L) {
         return 0L;
      }

      return (long)this.handler.insert(FabricConversions.toResource(variant), FabricConversions.saturate(mb), wrap(transaction)) * D;
   }

   @Override
   public long extract(FluidVariant variant, long maxAmount, TransactionContext transaction) {
      long mb = maxAmount / D;
      if (variant.isBlank() || mb <= 0L) {
         return 0L;
      }

      return (long)this.handler.extract(FabricConversions.toResource(variant), FabricConversions.saturate(mb), wrap(transaction)) * D;
   }

   @Override
   public Iterator<StorageView<FluidVariant>> iterator() {
      return new Iterator<>() {
         private int index = 0;

         @Override
         public boolean hasNext() {
            return this.index < FluidHandlerStorage.this.handler.size();
         }

         @Override
         public StorageView<FluidVariant> next() {
            return new SlotView(this.index++);
         }
      };
   }

   private final class SlotView implements StorageView<FluidVariant> {
      private final int index;

      private SlotView(int index) {
         this.index = index;
      }

      @Override
      public long extract(FluidVariant variant, long maxAmount, TransactionContext transaction) {
         long mb = maxAmount / D;
         if (variant.isBlank() || mb <= 0L) {
            return 0L;
         }

         return (long)FluidHandlerStorage.this.handler.extract(this.index, FabricConversions.toResource(variant), FabricConversions.saturate(mb), wrap(transaction)) * D;
      }

      @Override
      public boolean isResourceBlank() {
         return FluidHandlerStorage.this.handler.getResource(this.index).isEmpty();
      }

      @Override
      public FluidVariant getResource() {
         return FabricConversions.toVariant(FluidHandlerStorage.this.handler.getResource(this.index));
      }

      @Override
      public long getAmount() {
         return FluidHandlerStorage.this.handler.getAmountAsLong(this.index) * D;
      }

      @Override
      public long getCapacity() {
         return FluidHandlerStorage.this.handler.getCapacityAsLong(this.index, FluidHandlerStorage.this.handler.getResource(this.index)) * D;
      }
   }
}
