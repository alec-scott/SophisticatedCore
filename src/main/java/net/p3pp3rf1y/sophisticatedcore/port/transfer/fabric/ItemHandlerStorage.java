package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;

/**
 * Exposes a ResourceHandler of items as a Fabric SlottedStorage. Every call goes through the wrapped handler's own
 * insert / extract (so its filters, void behaviour and slot limits apply) and the handler's transaction journals,
 * which register with the caller's Fabric transaction: nothing changes until the outer transaction commits, and
 * contents-changed callbacks run once at that final commit. Empty slots are listed.
 */
public final class ItemHandlerStorage implements SlottedStorage<ItemVariant> {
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

   private static net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext ctx(TransactionContext transaction) {
      return net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction);
   }

   @Override
   public long insert(ItemVariant variant, long maxAmount, TransactionContext transaction) {
      if (variant.isBlank() || maxAmount <= 0L) {
         return 0L;
      }

      return this.handler.insert(FabricConversions.toResource(variant), FabricConversions.saturate(maxAmount), ctx(transaction));
   }

   @Override
   public long extract(ItemVariant variant, long maxAmount, TransactionContext transaction) {
      if (variant.isBlank() || maxAmount <= 0L) {
         return 0L;
      }

      return this.handler.extract(FabricConversions.toResource(variant), FabricConversions.saturate(maxAmount), ctx(transaction));
   }

   @Override
   public int getSlotCount() {
      return this.handler.size();
   }

   @Override
   public SingleSlotStorage<ItemVariant> getSlot(int slot) {
      if (slot < 0 || slot >= this.handler.size()) {
         throw new IndexOutOfBoundsException("Slot " + slot + " out of bounds for size " + this.handler.size());
      }

      return new SlotView(slot);
   }

   @Override
   public List<SingleSlotStorage<ItemVariant>> getSlots() {
      return new AbstractList<>() {
         @Override
         public SingleSlotStorage<ItemVariant> get(int index) {
            return ItemHandlerStorage.this.getSlot(index);
         }

         @Override
         public int size() {
            return ItemHandlerStorage.this.handler.size();
         }
      };
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   @Override
   public Iterator<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<ItemVariant>> iterator() {
      return (Iterator)this.getSlots().iterator();
   }

   private final class SlotView implements SingleSlotStorage<ItemVariant> {
      private final int index;

      private SlotView(int index) {
         this.index = index;
      }

      @Override
      public long insert(ItemVariant variant, long maxAmount, TransactionContext transaction) {
         if (variant.isBlank() || maxAmount <= 0L) {
            return 0L;
         }

         return ItemHandlerStorage.this.handler.insert(this.index, FabricConversions.toResource(variant), FabricConversions.saturate(maxAmount), ctx(transaction));
      }

      @Override
      public long extract(ItemVariant variant, long maxAmount, TransactionContext transaction) {
         if (variant.isBlank() || maxAmount <= 0L) {
            return 0L;
         }

         return ItemHandlerStorage.this.handler.extract(this.index, FabricConversions.toResource(variant), FabricConversions.saturate(maxAmount), ctx(transaction));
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
         ItemResource resource = ItemHandlerStorage.this.handler.getResource(this.index);
         return ItemHandlerStorage.this.handler.getCapacityAsLong(this.index, resource);
      }
   }
}
