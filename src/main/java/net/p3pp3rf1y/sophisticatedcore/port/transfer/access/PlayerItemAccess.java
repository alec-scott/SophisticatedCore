package net.p3pp3rf1y.sophisticatedcore.port.transfer.access;

import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.PlayerInventoryWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

final class PlayerItemAccess implements ItemAccess {
   private final PlayerInventoryWrapper inventoryWrapper;
   private final ResourceHandler<ItemResource> slot;

   PlayerItemAccess(PlayerInventoryWrapper inventoryWrapper, ResourceHandler<ItemResource> slot) {
      this.inventoryWrapper = inventoryWrapper;
      this.slot = slot;
   }

   @Override
   public ItemResource getResource() {
      return this.slot.getResource(0);
   }

   @Override
   public int getAmount() {
      return this.slot.getAmountAsInt(0);
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      int inserted = this.slot.insert(0, resource, amount, transaction);
      if (amount > inserted) {
         this.inventoryWrapper.placeItemBackInInventory(resource, amount - inserted, transaction);
      }

      return amount;
   }

   @Override
   public int extract(ItemResource resource, int amount, TransactionContext transaction) {
      return this.slot.extract(0, resource, amount, transaction);
   }
}
