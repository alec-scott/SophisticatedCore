package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/** ItemAccess over a Fabric ContainerItemContext. */
public final class ContextItemAccess implements ItemAccess {
   private final ContainerItemContext context;

   public ContextItemAccess(ContainerItemContext context) {
      this.context = context;
   }

   public ContainerItemContext context() {
      return this.context;
   }

   @Override
   public ItemResource getResource() {
      return FabricConversions.toResource(this.context.getItemVariant());
   }

   @Override
   public int getAmount() {
      return FabricConversions.saturate(this.context.getAmount());
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      return FabricConversions.saturate(this.context.insert(FabricConversions.toVariant(resource), amount, transaction.fabric()));
   }

   @Override
   public int extract(ItemResource resource, int amount, TransactionContext transaction) {
      return FabricConversions.saturate(this.context.extract(FabricConversions.toVariant(resource), amount, transaction.fabric()));
   }

   @Override
   public int exchange(ItemResource newResource, int amount, @Nullable TransactionContext transaction) {
      if (transaction == null) {
         return ItemAccess.super.exchange(newResource, amount, null);
      }

      return FabricConversions.saturate(this.context.exchange(FabricConversions.toVariant(newResource), amount, transaction.fabric()));
   }
}
