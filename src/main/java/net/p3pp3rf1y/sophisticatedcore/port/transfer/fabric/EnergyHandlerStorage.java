package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.energy.EnergyHandler;
import team.reborn.energy.api.EnergyStorage;

/** Exposes an EnergyHandler (FE) as a Team Reborn Energy storage (1 FE = 1 E). */
public final class EnergyHandlerStorage implements EnergyStorage {
   private final EnergyHandler handler;

   private EnergyHandlerStorage(EnergyHandler handler) {
      this.handler = handler;
   }

   public static EnergyStorage of(EnergyHandler handler) {
      if (handler instanceof FabricEnergyHandler wrapped) {
         return wrapped.storage();
      }

      return new EnergyHandlerStorage(handler);
   }

   public EnergyHandler handler() {
      return this.handler;
   }

   @Override
   public long insert(long maxAmount, TransactionContext transaction) {
      if (maxAmount <= 0L) {
         return 0L;
      }

      return this.handler.insert(FabricConversions.saturate(maxAmount), net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction));
   }

   @Override
   public long extract(long maxAmount, TransactionContext transaction) {
      if (maxAmount <= 0L) {
         return 0L;
      }

      return this.handler.extract(FabricConversions.saturate(maxAmount), net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction));
   }

   @Override
   public long getAmount() {
      return this.handler.getAmountAsLong();
   }

   @Override
   public long getCapacity() {
      return this.handler.getCapacityAsLong();
   }
}
