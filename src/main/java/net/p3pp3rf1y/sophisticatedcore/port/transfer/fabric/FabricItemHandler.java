package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/** Exposes a Fabric item Storage as a ResourceHandler. The slot layout is snapshotted at construction. */
public final class FabricItemHandler implements ResourceHandler<ItemResource> {
   private final Storage<ItemVariant> storage;
   private final List<StorageView<ItemVariant>> views = new ArrayList<>();
   private boolean unslottedUsed = false;

   private FabricItemHandler(Storage<ItemVariant> storage) {
      this.storage = storage;
      if (storage instanceof SlottedStorage<ItemVariant> slotted) {
         this.views.addAll(slotted.getSlots());
      } else {
         for (StorageView<ItemVariant> view : storage) {
            this.views.add(view);
         }
      }
   }

   public static ResourceHandler<ItemResource> of(Storage<ItemVariant> storage) {
      if (storage instanceof ItemHandlerStorage wrapped) {
         return wrapped.handler();
      }

      return new FabricItemHandler(storage);
   }

   Storage<ItemVariant> storage() {
      return this.storage;
   }

   @Override
   public int size() {
      return this.views.size();
   }

   @Override
   public ItemResource getResource(int index) {
      return FabricConversions.toResource(this.views.get(index).getResource());
   }

   @Override
   public long getAmountAsLong(int index) {
      return this.views.get(index).getAmount();
   }

   @Override
   public long getCapacityAsLong(int index, ItemResource resource) {
      return this.views.get(index).getCapacity();
   }

   @Override
   public boolean isValid(int index, ItemResource resource) {
      // Fabric storages cannot be asked this without a transaction; insert enforces it.
      return true;
   }

   @Override
   public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      StorageView<ItemVariant> view = this.views.get(index);
      if (view instanceof SingleSlotStorage<ItemVariant> slot) {
         return FabricConversions.saturate(slot.insert(FabricConversions.toVariant(resource), amount, transaction.fabric()));
      }

      // Views that cannot be addressed individually: forward to the whole storage once per handler.
      if (index == 0) {
         return this.insert(resource, amount, transaction);
      }

      return 0;
   }

   @Override
   public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      return FabricConversions.saturate(this.views.get(index).extract(FabricConversions.toVariant(resource), amount, transaction.fabric()));
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      return FabricConversions.saturate(this.storage.insert(FabricConversions.toVariant(resource), amount, transaction.fabric()));
   }

   @Override
   public int extract(ItemResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      return FabricConversions.saturate(this.storage.extract(FabricConversions.toVariant(resource), amount, transaction.fabric()));
   }
}
