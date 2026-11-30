package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.energy.EnergyHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import team.reborn.energy.api.EnergyStorage;

/** Exposes a Team Reborn Energy storage as an EnergyHandler. */
public final class FabricEnergyHandler implements EnergyHandler {
   private final EnergyStorage storage;

   private FabricEnergyHandler(EnergyStorage storage) {
      this.storage = storage;
   }

   public static EnergyHandler of(EnergyStorage storage) {
      if (storage instanceof EnergyHandlerStorage wrapped) {
         return wrapped.handler();
      }

      return new FabricEnergyHandler(storage);
   }

   EnergyStorage storage() {
      return this.storage;
   }

   @Override
   public long getAmountAsLong() {
      return this.storage.getAmount();
   }

   @Override
   public long getCapacityAsLong() {
      return this.storage.getCapacity();
   }

   @Override
   public int insert(int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonNegative(amount);
      return this.storage.supportsInsertion() ? FabricConversions.saturate(this.storage.insert(amount, transaction.fabric())) : 0;
   }

   @Override
   public int extract(int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonNegative(amount);
      return this.storage.supportsExtraction() ? FabricConversions.saturate(this.storage.extract(amount, transaction.fabric())) : 0;
   }
}
