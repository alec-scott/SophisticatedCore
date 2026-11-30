package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import java.util.Objects;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/** A handler whose contents live inside the data components of an item stack reached through an ItemAccess. */
public abstract class ItemAccessResourceHandler<T extends Resource> implements ResourceHandler<T> {
   protected final ItemAccess itemAccess;
   protected final int size;

   protected ItemAccessResourceHandler(ItemAccess itemAccess, int size) {
      this.itemAccess = itemAccess;
      this.size = size;
   }

   protected abstract T getResourceFrom(ItemResource accessResource, int index);

   protected abstract int getAmountFrom(ItemResource accessResource, int index);

   @Nullable
   protected abstract ItemResource update(ItemResource accessResource, int index, T newResource, int newAmount);

   @Override
   public boolean isValid(int index, T resource) {
      return true;
   }

   protected abstract int getCapacity(int index, T resource);

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public T getResource(int index) {
      Objects.checkIndex(index, this.size());
      return this.getResourceFrom(this.itemAccess.getResource(), index);
   }

   @Override
   public long getAmountAsLong(int index) {
      Objects.checkIndex(index, this.size());
      return (long)this.itemAccess.getAmount() * this.getAmountFrom(this.itemAccess.getResource(), index);
   }

   @Override
   public long getCapacityAsLong(int index, T resource) {
      Objects.checkIndex(index, this.size());
      return !resource.isEmpty() && !this.isValid(index, resource) ? 0L : (long)this.itemAccess.getAmount() * this.getCapacity(index, resource);
   }

   @Override
   public int insert(int index, T resource, int amount, TransactionContext transaction) {
      Objects.checkIndex(index, this.size());
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int accessAmount = this.itemAccess.getAmount();
      if (accessAmount == 0) {
         return 0;
      }

      int amountPerItem = amount / accessAmount;
      ItemResource accessResource = this.itemAccess.getResource();
      int currentAmountPerItem = this.getAmountFrom(accessResource, index);
      if ((currentAmountPerItem == 0 || resource.equals(this.getResourceFrom(accessResource, index))) && this.isValid(index, resource)) {
         int insertedPerItem = Math.min(amountPerItem, this.getCapacity(index, resource) - currentAmountPerItem);
         if (insertedPerItem > 0) {
            ItemResource filled = this.update(accessResource, index, resource, insertedPerItem + currentAmountPerItem);
            if (filled == null) {
               return insertedPerItem * this.itemAccess.extract(this.itemAccess.getResource(), accessAmount, transaction);
            }

            if (!filled.isEmpty()) {
               return insertedPerItem * this.itemAccess.exchange(filled, accessAmount, transaction);
            }
         }
      }

      return 0;
   }

   @Override
   public int extract(int index, T resource, int amount, TransactionContext transaction) {
      Objects.checkIndex(index, this.size());
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int accessAmount = this.itemAccess.getAmount();
      if (accessAmount == 0) {
         return 0;
      }

      ItemResource accessResource = this.itemAccess.getResource();
      T currentResource = this.getResourceFrom(accessResource, index);
      if (resource.equals(currentResource)) {
         int currentAmountPerItem = this.getAmountFrom(accessResource, index);
         int extractedPerItem = Math.min(amount / accessAmount, currentAmountPerItem);
         if (extractedPerItem > 0) {
            ItemResource emptied = this.update(accessResource, index, resource, currentAmountPerItem - extractedPerItem);
            if (emptied == null) {
               return extractedPerItem * this.itemAccess.extract(this.itemAccess.getResource(), accessAmount, transaction);
            }

            if (!emptied.isEmpty()) {
               return extractedPerItem * this.itemAccess.exchange(emptied, accessAmount, transaction);
            }
         }
      }

      return 0;
   }
}
