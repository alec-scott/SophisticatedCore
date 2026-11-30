package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import java.util.Objects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ValueIOSerializable;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.SnapshotJournal;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/** A single-slot item handler over an externally stored stack. */
public abstract class ItemStackResourceHandler extends SnapshotJournal<ItemStack> implements ResourceHandler<ItemResource>, ValueIOSerializable {
   public static final String VALUE_IO_KEY = "stack";

   protected abstract ItemStack getStack();

   protected abstract void setStack(ItemStack stack);

   protected boolean isValid(ItemResource resource) {
      return true;
   }

   protected int getCapacity(ItemResource resource) {
      return resource.isEmpty() ? Item.ABSOLUTE_MAX_STACK_SIZE : Math.min(resource.getMaxStackSize(), Item.ABSOLUTE_MAX_STACK_SIZE);
   }

   @Override
   public final int size() {
      return 1;
   }

   @Override
   public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
      Objects.checkIndex(index, this.size());
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      ItemStack currentStack = this.getStack();
      if ((currentStack.isEmpty() || resource.matches(currentStack)) && this.isValid(resource)) {
         int insertedAmount = Math.min(amount, this.getCapacity(resource) - currentStack.getCount());
         if (insertedAmount > 0) {
            this.updateSnapshots(transaction);
            currentStack = this.getStack();
            if (currentStack.isEmpty()) {
               currentStack = resource.toStack(insertedAmount);
            } else {
               currentStack.grow(insertedAmount);
            }

            this.setStack(currentStack);
            return insertedAmount;
         }
      }

      return 0;
   }

   @Override
   public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
      Objects.checkIndex(index, this.size());
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      ItemStack currentStack = this.getStack();
      if (resource.matches(currentStack)) {
         int extracted = Math.min(currentStack.getCount(), amount);
         if (extracted > 0) {
            this.updateSnapshots(transaction);
            currentStack = this.getStack();
            currentStack.shrink(extracted);
            this.setStack(currentStack);
            return extracted;
         }
      }

      return 0;
   }

   @Override
   public ItemResource getResource(int index) {
      Objects.checkIndex(index, this.size());
      return ItemResource.of(this.getStack());
   }

   @Override
   public long getAmountAsLong(int index) {
      Objects.checkIndex(index, this.size());
      return this.getStack().getCount();
   }

   @Override
   public long getCapacityAsLong(int index, ItemResource resource) {
      Objects.checkIndex(index, this.size());
      return !resource.isEmpty() && !this.isValid(resource) ? 0L : this.getCapacity(resource);
   }

   @Override
   public boolean isValid(int index, ItemResource resource) {
      Objects.checkIndex(index, this.size());
      TransferPreconditions.checkNonEmpty(resource);
      return this.isValid(resource);
   }

   @Override
   protected ItemStack createSnapshot() {
      ItemStack original = this.getStack();
      this.setStack(original.copy());
      return original;
   }

   @Override
   protected void revertToSnapshot(ItemStack snapshot) {
      this.setStack(snapshot);
   }

   @Override
   public void serialize(ValueOutput output) {
      if (!this.getStack().isEmpty()) {
         output.store(VALUE_IO_KEY, ItemStack.CODEC, this.getStack());
      }
   }

   @Override
   public void deserialize(ValueInput input) {
      this.setStack(input.read(VALUE_IO_KEY, ItemStack.CODEC).orElse(ItemStack.EMPTY));
   }

   @Override
   public String toString() {
      return this.getClass().getName() + "[" + this.getStack() + "]";
   }
}
