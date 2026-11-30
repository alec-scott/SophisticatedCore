package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandlerUtil;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.SnapshotJournal;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/** Player inventory view over the main, armor and offhand slots. */
public final class PlayerInventoryWrapper extends VanillaContainerWrapper {
   private final DroppedItems droppedItems = new DroppedItems();
   private final Inventory inventory;

   public static PlayerInventoryWrapper of(net.minecraft.world.entity.player.Player player) {
      return of(player.getInventory());
   }

   public static PlayerInventoryWrapper of(Inventory inventory) {
      return (PlayerInventoryWrapper)VanillaContainerWrapper.of(inventory);
   }

   PlayerInventoryWrapper(Inventory inventory) {
      super(inventory);
      this.inventory = inventory;
   }

   @Override
   void resize() {
      this.size = Inventory.SLOT_BODY_ARMOR;

      while (this.slotWrappers.size() < this.size) {
         this.slotWrappers.add(new SlotWrapper(this.slotWrappers.size()));
      }
   }

   @Override
   void onRootCommit() {
      super.onRootCommit();
      if (!this.inventory.player.level().isClientSide()) {
         this.inventory.player.containerMenu.broadcastChanges();
      }
   }

   public ResourceHandler<ItemResource> getSlot(int slot) {
      return this.getSlotWrapper(slot);
   }

   public ResourceHandler<ItemResource> getMainSlots() {
      return net.p3pp3rf1y.sophisticatedcore.port.transfer.RangedResourceHandler.of(this, 0, Inventory.INVENTORY_SIZE);
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
      int inserted = 0;
      ResourceHandler<ItemResource> selected = this.getSlot(this.inventory.getSelectedSlot());
      if (selected.getResource(0).equals(resource)) {
         inserted += selected.insert(resource, amount - inserted, transaction);
      }

      if (inserted < amount) {
         ResourceHandler<ItemResource> offhand = this.getSlot(Inventory.SLOT_OFFHAND);
         if (offhand.getResource(0).equals(resource)) {
            inserted += offhand.insert(resource, amount - inserted, transaction);
         }
      }

      if (inserted < amount) {
         inserted += ResourceHandlerUtil.insertStacking(this.getMainSlots(), resource, amount - inserted, transaction);
      }

      return inserted;
   }

   /** Inserts what fits; the remainder is dropped at the player once the root transaction commits. */
   public void placeItemBackInInventory(ItemResource resource, int amount, TransactionContext transaction) {
      int inserted = this.insert(resource, amount, transaction);
      if (inserted < amount && !this.inventory.player.level().isClientSide()) {
         this.droppedItems.addDrop(resource, amount - inserted, transaction);
      }
   }

   private record DropInfo(ItemResource resource, int amount) {
   }

   private final class DroppedItems extends SnapshotJournal<Integer> {
      final Deque<DropInfo> entries = new ArrayDeque<>();

      void addDrop(ItemResource resource, int amount, TransactionContext transaction) {
         this.updateSnapshots(transaction);
         this.entries.add(new DropInfo(resource, amount));
      }

      @Override
      protected Integer createSnapshot() {
         return this.entries.size();
      }

      @Override
      protected void revertToSnapshot(Integer snapshot) {
         while (this.entries.size() > snapshot) {
            this.entries.removeLast();
         }
      }

      @Override
      protected void onRootCommit(Integer originalState) {
         while (!this.entries.isEmpty()) {
            DropInfo info = this.entries.removeFirst();
            int remainder = info.amount();
            int maxStackSize = info.resource().getMaxStackSize();

            while (remainder > 0) {
               int dropped = Math.min(maxStackSize, remainder);
               ItemStack stack = info.resource().toStack(dropped);
               PlayerInventoryWrapper.this.inventory.player.drop(stack, false);
               remainder -= dropped;
            }
         }
      }
   }
}
