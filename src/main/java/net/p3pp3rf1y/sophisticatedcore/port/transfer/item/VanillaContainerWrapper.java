package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import com.google.common.collect.MapMaker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.RootCommitJournal;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

/** Exposes a vanilla Container as a ResourceHandler. Wrappers are cached per container so that snapshots are shared. */
public class VanillaContainerWrapper implements ResourceHandler<ItemResource> {
   private static final Map<Container, VanillaContainerWrapper> WRAPPERS = new MapMaker().weakKeys().weakValues().makeMap();
   private final Container container;
   int size;
   final List<SlotWrapper> slotWrappers = new ArrayList<>();
   private final RootCommitJournal setChangedJournal;

   public static ResourceHandler<ItemResource> of(Container container) {
      return internalOf(container);
   }

   public static ResourceHandler<ItemResource> ofUncached(Container container) {
      VanillaContainerWrapper wrapper = createWrapper(container);
      wrapper.resize();
      return wrapper;
   }

   static VanillaContainerWrapper internalOf(Container container) {
      VanillaContainerWrapper wrapper = WRAPPERS.computeIfAbsent(container, VanillaContainerWrapper::createWrapper);
      wrapper.resize();
      return wrapper;
   }

   private static VanillaContainerWrapper createWrapper(Container container) {
      return container instanceof Inventory inventory ? new PlayerInventoryWrapper(inventory) : new VanillaContainerWrapper(container);
   }

   VanillaContainerWrapper(Container container) {
      this.container = container;
      this.setChangedJournal = new RootCommitJournal(this::onRootCommit);
   }

   void resize() {
      this.size = this.container.getContainerSize();

      while (this.slotWrappers.size() < this.size) {
         this.slotWrappers.add(new SlotWrapper(this.slotWrappers.size()));
      }
   }

   SlotWrapper getSlotWrapper(int index) {
      Objects.checkIndex(index, this.size());
      return this.slotWrappers.get(index);
   }

   void onRootCommit() {
      this.container.setChanged();
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
      return this.getSlotWrapper(index).insert(0, resource, amount, transaction);
   }

   @Override
   public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
      return this.getSlotWrapper(index).extract(0, resource, amount, transaction);
   }

   @Override
   public ItemResource getResource(int index) {
      return this.getSlotWrapper(index).getResource(0);
   }

   @Override
   public long getAmountAsLong(int index) {
      return this.getSlotWrapper(index).getAmountAsLong(0);
   }

   @Override
   public long getCapacityAsLong(int index, ItemResource resource) {
      return this.getSlotWrapper(index).getCapacityAsLong(0, resource);
   }

   @Override
   public boolean isValid(int index, ItemResource resource) {
      return this.getSlotWrapper(index).isValid(0, resource);
   }

   @Override
   public String toString() {
      return "VanillaContainerWrapper{container=" + this.container + "}";
   }

   Container container() {
      return this.container;
   }

   class SlotWrapper extends ItemStackResourceHandler {
      private final int index;

      SlotWrapper(int index) {
         this.index = index;
      }

      @Override
      protected ItemStack getStack() {
         return VanillaContainerWrapper.this.container.getItem(this.index);
      }

      @Override
      protected void setStack(ItemStack item) {
         VanillaContainerWrapper.this.container.setItem(this.index, item);
      }

      @Override
      protected boolean isValid(ItemResource resource) {
         return VanillaContainerWrapper.this.container.canPlaceItem(this.index, resource.toStack());
      }

      @Override
      protected int getCapacity(ItemResource resource) {
         Container container = VanillaContainerWrapper.this.container;
         if (this.index == 1 && resource.is(Items.BUCKET) && container instanceof AbstractFurnaceBlockEntity) {
            return 1;
         }

         if (this.index < 3 && container instanceof BrewingStandBlockEntity) {
            return 1;
         }

         return resource.isEmpty() ? container.getMaxStackSize() : container.getMaxStackSize(resource.toStack());
      }

      @Override
      public void updateSnapshots(TransactionContext transaction) {
         super.updateSnapshots(transaction);
         VanillaContainerWrapper.this.setChangedJournal.updateSnapshots(transaction);
      }

      @Override
      public String toString() {
         return "vanilla container wrapper[container=" + VanillaContainerWrapper.this.container + ",slot=" + this.index + "]";
      }
   }
}
