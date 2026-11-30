package net.p3pp3rf1y.sophisticatedcore.port.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

public class DeferredItem<I extends Item> extends DeferredHolder<Item, I> implements ItemLike {
   public DeferredItem(ResourceKey<Item> key, I value) {
      super(key, value);
   }

   @Override
   public Item asItem() {
      return this.get();
   }
}
