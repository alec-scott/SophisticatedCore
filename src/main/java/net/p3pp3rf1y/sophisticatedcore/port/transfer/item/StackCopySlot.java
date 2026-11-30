package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A slot that reads and writes copies of an externally stored stack. */
public abstract class StackCopySlot extends Slot {
   private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
   @Nullable
   protected ItemStack cachedReturnedStack = null;

   public StackCopySlot(int slot, int x, int y) {
      super(EMPTY_INVENTORY, slot, x, y);
   }

   protected abstract ItemStack getStackCopy();

   protected abstract void setStackCopy(ItemStack stack);

   @Override
   public final ItemStack getItem() {
      return this.cachedReturnedStack = this.getStackCopy();
   }

   @Override
   public final void set(ItemStack stack) {
      this.setStackCopy(stack);
      this.cachedReturnedStack = stack;
   }

   @Override
   public final void setChanged() {
      if (this.cachedReturnedStack != null && !ItemStack.matches(this.cachedReturnedStack, this.getStackCopy())) {
         this.set(this.cachedReturnedStack);
      }
   }

   @Override
   public ItemStack remove(int amount) {
      ItemStack stack = this.getStackCopy().copy();
      ItemStack ret = stack.split(amount);
      this.set(stack);
      this.clearCachedReturnStack();
      return ret;
   }

   protected void clearCachedReturnStack() {
      this.cachedReturnedStack = null;
   }
}
