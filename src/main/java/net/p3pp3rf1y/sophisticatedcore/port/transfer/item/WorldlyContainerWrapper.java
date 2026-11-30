package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/** Exposes one side of a WorldlyContainer as a ResourceHandler. */
public class WorldlyContainerWrapper implements ResourceHandler<ItemResource> {
   private final WorldlyContainer container;
   private final VanillaContainerWrapper wrapper;
   @Nullable
   private final Direction side;

   public WorldlyContainerWrapper(WorldlyContainer container, @Nullable Direction side) {
      this.container = container;
      this.wrapper = VanillaContainerWrapper.internalOf(container);
      this.side = side;
   }

   private int convertSlot(int slot) {
      if (slot < 0) {
         throw new IndexOutOfBoundsException("Cannot access container with negative slot index: " + slot);
      }

      if (this.side == null) {
         return slot;
      }

      int[] slots = this.container.getSlotsForFace(this.side);
      if (slot >= slots.length) {
         throw new IndexOutOfBoundsException("Cannot access worldly container on side " + this.side + " : out of bounds slot index " + slot + " with size " + slots.length);
      }

      return slots[slot];
   }

   @Override
   public int size() {
      return this.side == null ? this.container.getContainerSize() : this.container.getSlotsForFace(this.side).length;
   }

   @Override
   public ItemResource getResource(int index) {
      return this.wrapper.getResource(this.convertSlot(index));
   }

   @Override
   public long getAmountAsLong(int index) {
      return this.wrapper.getAmountAsLong(this.convertSlot(index));
   }

   @Override
   public long getCapacityAsLong(int index, ItemResource resource) {
      return this.wrapper.getCapacityAsLong(this.convertSlot(index), resource);
   }

   @Override
   public boolean isValid(int index, ItemResource resource) {
      return this.wrapper.isValid(this.convertSlot(index), resource);
   }

   @Override
   public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
      int convertedSlot = this.convertSlot(index);
      if (!this.container.canPlaceItemThroughFace(convertedSlot, resource.toStack(), this.side)) {
         return 0;
      }

      return this.wrapper.insert(convertedSlot, resource, amount, transaction);
   }

   @Override
   public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
      int convertedSlot = this.convertSlot(index);
      if (this.side != null && !this.container.canTakeItemThroughFace(convertedSlot, resource.toStack(), this.side)) {
         return 0;
      }

      return this.wrapper.extract(convertedSlot, resource, amount, transaction);
   }
}
