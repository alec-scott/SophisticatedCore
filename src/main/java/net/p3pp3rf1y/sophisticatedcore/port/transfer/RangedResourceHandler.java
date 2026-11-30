package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import java.util.Objects;
import java.util.function.Supplier;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

public class RangedResourceHandler<T extends Resource> extends DelegatingResourceHandler<T> {
   protected final int start;
   protected final int end;

   public static <T extends Resource> RangedResourceHandler<T> of(ResourceHandler<T> delegate, int start, int end) {
      return new RangedResourceHandler<>(() -> delegate, start, end);
   }

   public static <T extends Resource> RangedResourceHandler<T> ofSingleIndex(ResourceHandler<T> delegate, int index) {
      return new RangedResourceHandler<>(() -> delegate, index, index + 1);
   }

   protected RangedResourceHandler(Supplier<ResourceHandler<T>> delegate, int start, int end) {
      super(delegate);
      if (start < 0 || start >= end) {
         throw new IndexOutOfBoundsException("Invalid range: start=" + start + ", end=" + end);
      }

      int delegateSize = delegate.get().size();
      if (end > delegateSize) {
         throw new IndexOutOfBoundsException("Invalid range: end " + end + " is larger than the size of the handler " + delegateSize);
      }

      this.start = start;
      this.end = end;
   }

   @Override
   public int size() {
      return this.end - this.start;
   }

   @Override
   protected int convertIndex(int index) {
      Objects.checkIndex(index, this.size());
      return index + this.start;
   }

   @Override
   public int extract(T resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int extracted = 0;
      ResourceHandler<T> handler = this.getDelegate();

      for (int index = this.start; index < this.end && extracted < amount; index++) {
         extracted += handler.extract(index, resource, amount - extracted, transaction);
      }

      return extracted;
   }

   @Override
   public int insert(T resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int inserted = 0;
      ResourceHandler<T> handler = this.getDelegate();

      for (int index = this.start; index < this.end && inserted < amount; index++) {
         inserted += handler.insert(index, resource, amount - inserted, transaction);
      }

      return inserted;
   }
}
