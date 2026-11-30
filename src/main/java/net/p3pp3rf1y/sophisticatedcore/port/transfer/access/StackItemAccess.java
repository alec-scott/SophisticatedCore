package net.p3pp3rf1y.sophisticatedcore.port.transfer.access;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.VanillaContainerWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

final class StackItemAccess implements ItemAccess {
   private final Item item;
   private final ResourceHandler<ItemResource> wrapper;

   StackItemAccess(ItemStack stack) {
      this.item = stack.getItem();
      this.wrapper = VanillaContainerWrapper.ofUncached(new SimpleContainer(stack) {
         @Override
         public void setItem(int slot, ItemStack newStack) {
            this.getItems().set(slot, newStack);
         }
      });
   }

   @Override
   public ItemResource getResource() {
      return this.wrapper.getResource(0);
   }

   @Override
   public int getAmount() {
      return this.wrapper.getAmountAsInt(0);
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      return !resource.is(this.item) ? 0 : this.wrapper.insert(resource, amount, transaction);
   }

   @Override
   public int extract(ItemResource resource, int amount, TransactionContext transaction) {
      return this.wrapper.extract(resource, amount, transaction);
   }
}
