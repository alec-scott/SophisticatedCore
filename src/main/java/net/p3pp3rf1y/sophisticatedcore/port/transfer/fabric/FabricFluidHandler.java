package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid.FluidResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/**
 * Exposes a Fabric fluid Storage as a ResourceHandler in mB. Amounts are converted from droplets, rounding down;
 * transfers are made in whole multiples of 81 droplets so that the reported amount always matches what moved.
 */
public final class FabricFluidHandler implements ResourceHandler<FluidResource> {
   private static final long D = FabricConversions.DROPLETS_PER_MB;
   private final Storage<FluidVariant> storage;
   private final List<StorageView<FluidVariant>> views = new ArrayList<>();

   private FabricFluidHandler(Storage<FluidVariant> storage) {
      this.storage = storage;
      if (storage instanceof SlottedStorage<FluidVariant> slotted) {
         this.views.addAll(slotted.getSlots());
      } else {
         for (StorageView<FluidVariant> view : storage) {
            this.views.add(view);
         }
      }
   }

   public static ResourceHandler<FluidResource> of(Storage<FluidVariant> storage) {
      if (storage instanceof FluidHandlerStorage wrapped) {
         return wrapped.handler();
      }

      return new FabricFluidHandler(storage);
   }

   Storage<FluidVariant> storage() {
      return this.storage;
   }

   @Override
   public int size() {
      return this.views.size();
   }

   @Override
   public FluidResource getResource(int index) {
      return FabricConversions.toResource(this.views.get(index).getResource());
   }

   @Override
   public long getAmountAsLong(int index) {
      return this.views.get(index).getAmount() / D;
   }

   @Override
   public long getCapacityAsLong(int index, FluidResource resource) {
      return this.views.get(index).getCapacity() / D;
   }

   @Override
   public boolean isValid(int index, FluidResource resource) {
      return true;
   }

   private interface Mover {
      long move(long droplets, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext tx);
   }

   /** Moves up to mb millibuckets, re-running with a rounded amount if the storage moved a fractional number. */
   private static int moveWhole(int mb, TransactionContext transaction, Mover mover) {
      if (mb <= 0) {
         return 0;
      }

      try (Transaction first = Transaction.openNested(transaction.fabric())) {
         long moved = mover.move(mb * D, first);
         if (moved <= 0L) {
            return 0;
         }

         if (moved % D == 0L) {
            first.commit();
            return (int)(moved / D);
         }
      }

      long whole = 0L;
      try (Transaction probe = Transaction.openNested(transaction.fabric())) {
         whole = mover.move(mb * D, probe) / D * D;
      }

      if (whole <= 0L) {
         return 0;
      }

      try (Transaction second = Transaction.openNested(transaction.fabric())) {
         long moved = mover.move(whole, second);
         if (moved == whole) {
            second.commit();
            return (int)(moved / D);
         }
      }

      return 0;
   }

   @Override
   public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      StorageView<FluidVariant> view = this.views.get(index);
      FluidVariant variant = FabricConversions.toVariant(resource);
      if (view instanceof SingleSlotStorage<FluidVariant> slot) {
         return moveWhole(amount, transaction, (droplets, tx) -> slot.insert(variant, droplets, tx));
      }

      return index == 0 ? this.insert(resource, amount, transaction) : 0;
   }

   @Override
   public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      StorageView<FluidVariant> view = this.views.get(index);
      FluidVariant variant = FabricConversions.toVariant(resource);
      return moveWhole(amount, transaction, (droplets, tx) -> view.extract(variant, droplets, tx));
   }

   @Override
   public int insert(FluidResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      FluidVariant variant = FabricConversions.toVariant(resource);
      return moveWhole(amount, transaction, (droplets, tx) -> this.storage.insert(variant, droplets, tx));
   }

   @Override
   public int extract(FluidResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      FluidVariant variant = FabricConversions.toVariant(resource);
      return moveWhole(amount, transaction, (droplets, tx) -> this.storage.extract(variant, droplets, tx));
   }
}
