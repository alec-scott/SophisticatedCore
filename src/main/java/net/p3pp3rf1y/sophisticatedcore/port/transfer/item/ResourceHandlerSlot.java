package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.IndexModifier;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;

public class ResourceHandlerSlot extends StackCopySlot implements net.p3pp3rf1y.sophisticatedcore.port.util.IIdentifiedInventorySlot {
   private final ResourceHandler<ItemResource> handler;
   private final IndexModifier<ItemResource> slotModifier;

   public ResourceHandlerSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier, int handlerSlot, int xPosition, int yPosition) {
      super(handlerSlot, xPosition, yPosition);
      this.handler = handler;
      this.slotModifier = slotModifier;
   }

   @Override
   public boolean mayPlace(ItemStack stack) {
      return !stack.isEmpty() && this.handler.isValid(this.getContainerSlot(), ItemResource.of(stack));
   }

   @Override
   protected ItemStack getStackCopy() {
      return this.handler.getResource(this.getContainerSlot()).toStack(this.handler.getAmountAsInt(this.getContainerSlot()));
   }

   @Override
   protected void setStackCopy(ItemStack stack) {
      this.slotModifier.set(this.getContainerSlot(), ItemResource.of(stack), stack.getCount());
   }

   @Override
   public void onQuickCraft(ItemStack oldStackIn, ItemStack newStackIn) {
   }

   @Override
   public int getMaxStackSize() {
      return this.handler.getCapacityAsInt(this.getContainerSlot(), ItemResource.EMPTY);
   }

   @Override
   public int getMaxStackSize(ItemStack stack) {
      return this.handler.getCapacityAsInt(this.getContainerSlot(), ItemResource.of(stack));
   }

   @Override
   public boolean mayPickup(Player player) {
      ItemResource resource = this.handler.getResource(this.getContainerSlot());
      if (resource.isEmpty()) {
         return false;
      }

      try (Transaction tx = Transaction.openRoot()) {
         return this.handler.extract(this.getContainerSlot(), resource, 1, tx) == 1;
      }
   }

   public ResourceHandler<ItemResource> getResourceHandler() {
      return this.handler;
   }

   public boolean isSameInventory(Slot other) {
      return other instanceof ResourceHandlerSlot rhs && rhs.handler == this.handler;
   }
}
