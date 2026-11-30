package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import com.google.common.primitives.Ints;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/** Indexed, transactional resource container (NeoForge 26.1 transfer API shape). Amounts are in the natural unit of the resource (items, mB). */
public interface ResourceHandler<T extends Resource> {
   int size();

   T getResource(int index);

   long getAmountAsLong(int index);

   default int getAmountAsInt(int index) {
      return Ints.saturatedCast(this.getAmountAsLong(index));
   }

   long getCapacityAsLong(int index, T resource);

   default int getCapacityAsInt(int index, T resource) {
      return Ints.saturatedCast(this.getCapacityAsLong(index, resource));
   }

   boolean isValid(int index, T resource);

   int insert(int index, T resource, int amount, TransactionContext transaction);

   default int insert(T resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int inserted = 0;
      int size = this.size();

      for (int index = 0; index < size; index++) {
         inserted += this.insert(index, resource, amount - inserted, transaction);
         if (inserted == amount) {
            break;
         }
      }

      return inserted;
   }

   int extract(int index, T resource, int amount, TransactionContext transaction);

   default int extract(T resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int extracted = 0;
      int size = this.size();

      for (int index = 0; index < size; index++) {
         extracted += this.extract(index, resource, amount - extracted, transaction);
         if (extracted == amount) {
            break;
         }
      }

      return extracted;
   }
}
