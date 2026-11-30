package net.p3pp3rf1y.sophisticatedcore.port.transfer.access;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.RangedResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.PlayerInventoryWrapper;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/** A reference to a stack that can be replaced in place (a player slot, a handler index, a Fabric ContainerItemContext). */
public interface ItemAccess {
   static ItemAccess forPlayerInteraction(Player player, InteractionHand hand) {
      return forPlayerSlot(player, hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND);
   }

   static ItemAccess forPlayerSlot(Player player, int slot) {
      PlayerInventoryWrapper wrapper = PlayerInventoryWrapper.of(player);
      return new PlayerItemAccess(wrapper, RangedResourceHandler.ofSingleIndex(wrapper, slot));
   }

   static ItemAccess forHandlerIndex(ResourceHandler<ItemResource> handler, int index) {
      return new HandlerItemAccess(handler, index);
   }

   static ItemAccess forHandlerIndexStrict(ResourceHandler<ItemResource> handler, int index) {
      return new HandlerItemAccess(RangedResourceHandler.ofSingleIndex(handler, index), 0);
   }

   static ItemAccess forStack(ItemStack stack) {
      if (stack.isEmpty()) {
         throw new IllegalArgumentException("Expected stack to be non-empty.");
      }

      return new StackItemAccess(stack);
   }

   /** NeoForge ItemAccess#getCapability. */
   @Nullable
   default <T> T getCapability(net.p3pp3rf1y.sophisticatedcore.port.capabilities.ItemCapability<T, ItemAccess> capability) {
      return capability.getCapability(this.getResource().toStack(this.getAmount()), this);
   }

   ItemResource getResource();

   int getAmount();

   int insert(ItemResource resource, int amount, TransactionContext transaction);

   int extract(ItemResource resource, int amount, TransactionContext transaction);

   default int exchange(ItemResource newResource, int amount, @Nullable TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(newResource, amount);
      ItemResource currentResource = this.getResource();
      TransferPreconditions.checkNonEmpty(currentResource);

      try (Transaction sub = Transaction.open(transaction)) {
         int extracted = this.extract(currentResource, amount, sub);
         if (extracted > 0) {
            int inserted = this.insert(newResource, extracted, sub);
            if (inserted == extracted) {
               sub.commit();
               return extracted;
            }
         }
      }

      return 0;
   }
}
