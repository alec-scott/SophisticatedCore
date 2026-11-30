package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import java.util.function.Predicate;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.ResourceStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public final class ResourceHandlerUtil {
   private ResourceHandlerUtil() {
   }

   public static boolean isEmpty(Resource resource, int amount) {
      return resource.isEmpty() || amount <= 0;
   }

   public static boolean isEmpty(ResourceHandler<? extends Resource> handler) {
      for (int i = 0; i < handler.size(); i++) {
         if (handler.getAmountAsLong(i) > 0L) {
            return false;
         }
      }

      return true;
   }

   public static <T extends Resource> boolean isFull(ResourceHandler<T> handler) {
      if (handler instanceof net.p3pp3rf1y.sophisticatedcore.inventory.IInsertBlockOverride insertBlockOverride) {
         return insertBlockOverride.isInsertBlocked();
      }

      for (int i = 0; i < handler.size(); i++) {
         T resource = handler.getResource(i);
         if (handler.getAmountAsLong(i) < handler.getCapacityAsLong(i, resource)) {
            return false;
         }
      }

      return true;
   }

   /** Inserts into slots that already hold the resource first, then into the remaining slots. */
   public static <T extends Resource> int insertStacking(ResourceHandler<T> handler, T resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int inserted = 0;
      int size = handler.size();

      for (int i = 0; i < size && inserted < amount; i++) {
         if (handler.getAmountAsLong(i) > 0L && resource.equals(handler.getResource(i))) {
            inserted += handler.insert(i, resource, amount - inserted, transaction);
         }
      }

      for (int i = 0; i < size && inserted < amount; i++) {
         inserted += handler.insert(i, resource, amount - inserted, transaction);
      }

      return inserted;
   }

   @Nullable
   public static <T extends Resource> T findExtractableResource(ResourceHandler<T> handler, Predicate<T> filter, @Nullable TransactionContext transaction) {
      for (int i = 0; i < handler.size(); i++) {
         T resource = handler.getResource(i);
         if (!resource.isEmpty() && filter.test(resource)) {
            try (Transaction tx = Transaction.open(transaction)) {
               if (handler.extract(i, resource, Integer.MAX_VALUE, tx) > 0) {
                  return resource;
               }
            }
         }
      }

      return null;
   }

   @Nullable
   public static <T extends Resource> ResourceStack<T> extractFirst(
      @Nullable ResourceHandler<T> handler, Predicate<T> filter, int amount, @Nullable TransactionContext transaction
   ) {
      TransferPreconditions.checkNonNegative(amount);
      if (handler == null || amount == 0) {
         return null;
      }

      T resource = findExtractableResource(handler, filter, transaction);
      if (resource == null) {
         return null;
      }

      try (Transaction tx = Transaction.open(transaction)) {
         int extracted = handler.extract(resource, amount, tx);
         if (extracted > 0) {
            tx.commit();
            return new ResourceStack<>(resource, extracted);
         }

         return null;
      }
   }

   public static <T extends Resource> boolean contains(ResourceHandler<T> handler, T resource) {
      return indexOf(handler, resource) >= 0;
   }

   public static <T extends Resource> int indexOf(ResourceHandler<T> handler, T resource) {
      for (int i = 0; i < handler.size(); i++) {
         if (handler.getAmountAsLong(i) > 0L && resource.equals(handler.getResource(i))) {
            return i;
         }
      }

      return -1;
   }
}
