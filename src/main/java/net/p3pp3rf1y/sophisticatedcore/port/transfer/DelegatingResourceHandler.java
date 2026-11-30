package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import java.util.function.Supplier;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

public class DelegatingResourceHandler<T extends Resource> implements ResourceHandler<T> {
   protected final Supplier<ResourceHandler<T>> delegate;

   public DelegatingResourceHandler(Supplier<ResourceHandler<T>> delegate) {
      this.delegate = delegate;
   }

   protected ResourceHandler<T> getDelegate() {
      return this.delegate.get();
   }

   protected int convertIndex(int index) {
      return index;
   }

   @Override
   public int size() {
      return this.getDelegate().size();
   }

   @Override
   public T getResource(int index) {
      return this.getDelegate().getResource(this.convertIndex(index));
   }

   @Override
   public long getAmountAsLong(int index) {
      return this.getDelegate().getAmountAsLong(this.convertIndex(index));
   }

   @Override
   public long getCapacityAsLong(int index, T resource) {
      return this.getDelegate().getCapacityAsLong(this.convertIndex(index), resource);
   }

   @Override
   public boolean isValid(int index, T resource) {
      return this.getDelegate().isValid(this.convertIndex(index), resource);
   }

   @Override
   public int insert(int index, T resource, int amount, TransactionContext transaction) {
      return this.getDelegate().insert(this.convertIndex(index), resource, amount, transaction);
   }

   @Override
   public int extract(int index, T resource, int amount, TransactionContext transaction) {
      return this.getDelegate().extract(this.convertIndex(index), resource, amount, transaction);
   }
}
