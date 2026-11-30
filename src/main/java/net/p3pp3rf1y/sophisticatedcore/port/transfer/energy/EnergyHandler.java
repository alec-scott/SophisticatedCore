package net.p3pp3rf1y.sophisticatedcore.port.transfer.energy;

import com.google.common.primitives.Ints;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/** Transactional energy container. Energy is measured in FE, which maps 1:1 to Team Reborn Energy units. */
public interface EnergyHandler {
   long getAmountAsLong();

   default int getAmountAsInt() {
      return Ints.saturatedCast(this.getAmountAsLong());
   }

   long getCapacityAsLong();

   default int getCapacityAsInt() {
      return Ints.saturatedCast(this.getCapacityAsLong());
   }

   int insert(int amount, TransactionContext transaction);

   int extract(int amount, TransactionContext transaction);
}
