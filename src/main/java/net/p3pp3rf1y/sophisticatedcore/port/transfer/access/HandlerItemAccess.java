package net.p3pp3rf1y.sophisticatedcore.port.transfer.access;

import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

final class HandlerItemAccess implements ItemAccess {
   private final ResourceHandler<ItemResource> handler;
   private final int index;

   HandlerItemAccess(ResourceHandler<ItemResource> handler, int index) {
      this.handler = handler;
      this.index = index;
   }

   @Override
   public ItemResource getResource() {
      return this.handler.getResource(this.index);
   }

   @Override
   public int getAmount() {
      return this.handler.getAmountAsInt(this.index);
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      return this.handler.insert(this.index, resource, amount, transaction);
   }

   @Override
   public int extract(ItemResource resource, int amount, TransactionContext transaction) {
      return this.handler.extract(this.index, resource, amount, transaction);
   }
}
