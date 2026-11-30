package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import java.util.Iterator;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;

/** Exposes a ResourceHandler of items as a Fabric Storage. */
public final class ItemHandlerStorage implements Storage<ItemVariant> {
   private final ResourceHandler<ItemResource> handler;

   private ItemHandlerStorage(ResourceHandler<ItemResource> handler) {
      this.handler = handler;
   }

   public static Storage<ItemVariant> of(ResourceHandler<ItemResource> handler) {
      if (handler instanceof FabricItemHandler wrapped) {
         return wrapped.storage();
      }

      return new ItemHandlerStorage(handler);
   }

   public ResourceHandler<ItemResource> handler() {
      return this.handler;
   }

   @Override
   public long insert(ItemVariant variant, long maxAmount, TransactionContext transaction) {
      if (variant.isBlank() || maxAmount <= 0L) {
         return 0L;
      }

      return this.handler.insert(FabricConversions.toResource(variant), FabricConversions.saturate(maxAmount), net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction));
   }

   @Override
   public long extract(ItemVariant variant, long maxAmount, TransactionContext transaction) {
      if (variant.isBlank() || maxAmount <= 0L) {
         return 0L;
      }

      return this.handler.extract(FabricConversions.toResource(variant), FabricConversions.saturate(maxAmount), net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction));
   }

   @Override
   public Iterator<StorageView<ItemVariant>> iterator() {
      return new Iterator<>() {
         private int index = 0;

         @Override
         public boolean hasNext() {
            return this.index < ItemHandlerStorage.this.handler.size();
         }

         @Override
         public StorageView<ItemVariant> next() {
            return new SlotView(this.index++);
         }
      };
   }

   private final class SlotView implements StorageView<ItemVariant> {
      private final int index;

      private SlotView(int index) {
         this.index = index;
      }

      @Override
      public long extract(ItemVariant variant, long maxAmount, TransactionContext transaction) {
         if (variant.isBlank() || maxAmount <= 0L) {
            return 0L;
         }

         return ItemHandlerStorage.this.handler.extract(
            this.index,
            FabricConversions.toResource(variant),
            FabricConversions.saturate(maxAmount),
            net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction)
         );
      }

      @Override
      public boolean isResourceBlank() {
         return ItemHandlerStorage.this.handler.getResource(this.index).isEmpty();
      }

      @Override
      public ItemVariant getResource() {
         return FabricConversions.toVariant(ItemHandlerStorage.this.handler.getResource(this.index));
      }

      @Override
      public long getAmount() {
         return ItemHandlerStorage.this.handler.getAmountAsLong(this.index);
      }

      @Override
      public long getCapacity() {
         return ItemHandlerStorage.this.handler.getCapacityAsLong(this.index, ItemHandlerStorage.this.handler.getResource(this.index));
      }
   }
}
