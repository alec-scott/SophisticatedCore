package net.p3pp3rf1y.sophisticatedcore.port.transfer.access;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.SnapshotJournal;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/**
 * Access to a stack that is changed in place (count and components), like NeoForge's {@code ItemAccess.forStack}. Upgrade
 * wrappers hand their own upgrade stack over, so changes made through the access (cooking inventory, battery slots) must
 * reach that stack. The item of the stack never changes; an emptied stack (count 0) only accepts the same item again.
 */
final class StackItemAccess implements ItemAccess {
   private final ItemStack stack;
   private final Item item;
   private final Journal journal = new Journal();

   StackItemAccess(ItemStack stack) {
      this.stack = stack;
      this.item = stack.getItem();
   }

   @Override
   public ItemResource getResource() {
      return ItemResource.of(this.stack);
   }

   @Override
   public int getAmount() {
      return Math.max(0, this.stack.getCount());
   }

   @Override
   public int insert(ItemResource resource, int amount, TransactionContext transaction) {
      if (resource.isEmpty() || amount <= 0 || !resource.is(this.item)) {
         return 0;
      }

      if (this.stack.getCount() <= 0) {
         int inserted = Math.min(amount, resource.getMaxStackSize());
         this.journal.updateSnapshots(transaction);
         this.stack.setCount(inserted);
         ((PatchedDataComponentMap) this.stack.getComponents()).restorePatch(resource.getComponentsPatch());
         return inserted;
      }

      if (!resource.matches(this.stack)) {
         return 0;
      }

      int inserted = Math.min(amount, this.stack.getMaxStackSize() - this.stack.getCount());
      if (inserted > 0) {
         this.journal.updateSnapshots(transaction);
         this.stack.grow(inserted);
      }
      return Math.max(inserted, 0);
   }

   @Override
   public int extract(ItemResource resource, int amount, TransactionContext transaction) {
      if (resource.isEmpty() || amount <= 0 || this.stack.getCount() <= 0 || !resource.matches(this.stack)) {
         return 0;
      }

      int extracted = Math.min(amount, this.stack.getCount());
      this.journal.updateSnapshots(transaction);
      this.stack.shrink(extracted);
      return extracted;
   }

   private record Snapshot(int count, DataComponentPatch patch) {
   }

   private final class Journal extends SnapshotJournal<Snapshot> {
      @Override
      protected Snapshot createSnapshot() {
         return new Snapshot(StackItemAccess.this.stack.getCount(),
               StackItemAccess.this.stack.getCount() > 0 ? StackItemAccess.this.stack.getComponentsPatch() : DataComponentPatch.EMPTY);
      }

      @Override
      protected void revertToSnapshot(Snapshot snapshot) {
         StackItemAccess.this.stack.setCount(snapshot.count());
         if (snapshot.count() > 0) {
            ((PatchedDataComponentMap) StackItemAccess.this.stack.getComponents()).restorePatch(snapshot.patch());
         }
      }
   }
}
