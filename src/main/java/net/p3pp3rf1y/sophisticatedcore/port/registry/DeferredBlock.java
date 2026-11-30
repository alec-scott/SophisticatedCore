package net.p3pp3rf1y.sophisticatedcore.port.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class DeferredBlock<B extends Block> extends DeferredHolder<Block, B> implements ItemLike {
   public DeferredBlock(ResourceKey<Block> key, B value) {
      super(key, value);
   }

   @Override
   public Item asItem() {
      return this.get().asItem();
   }
}
