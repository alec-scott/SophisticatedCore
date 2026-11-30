package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public final class ItemUtil {
   private ItemUtil() {
   }

   public static ItemStack getStack(ResourceHandler<ItemResource> handler, int index) {
      ItemResource resource = handler.getResource(index);
      return resource.isEmpty() ? ItemStack.EMPTY : resource.toStack(handler.getAmountAsInt(index));
   }

   public static ItemStack insertItemReturnRemaining(
      ResourceHandler<ItemResource> handler, ItemStack stack, boolean simulate, @Nullable TransactionContext transaction
   ) {
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      try (Transaction tx = Transaction.open(transaction)) {
         int inserted = handler.insert(ItemResource.of(stack), stack.getCount(), tx);
         if (!simulate) {
            tx.commit();
         }

         int leftover = stack.getCount() - inserted;
         return leftover == 0 ? ItemStack.EMPTY : stack.copyWithCount(leftover);
      }
   }

   public static ItemStack insertItemReturnRemaining(
      ResourceHandler<ItemResource> handler, int index, ItemStack stack, boolean simulate, @Nullable TransactionContext transaction
   ) {
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      try (Transaction tx = Transaction.open(transaction)) {
         int inserted = handler.insert(index, ItemResource.of(stack), stack.getCount(), tx);
         if (!simulate) {
            tx.commit();
         }

         int leftover = stack.getCount() - inserted;
         return leftover == 0 ? ItemStack.EMPTY : stack.copyWithCount(leftover);
      }
   }
}
