package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;
import org.jetbrains.annotations.Nullable;

/** An immutable item type plus data components, without an amount. */
public final class ItemResource implements Resource, DataComponentHolder {
   public static final ItemResource EMPTY = new ItemResource(ItemStack.EMPTY);
   public static final Codec<ItemResource> CODEC = Codec.lazyInitialized(
      () -> RecordCodecBuilder.create(
         i -> i.group(
               BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(ItemResource::typeHolder),
               DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemResource::getComponentsPatch)
            )
            .apply(i, ItemResource::of)
      )
   );
   public static final Codec<ItemResource> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
      .xmap(optional -> optional.orElse(EMPTY), resource -> resource.isEmpty() ? Optional.empty() : Optional.of(resource));
   private final ItemStack innerStack;

   private ItemResource(ItemStack stack) {
      this.innerStack = stack;
   }

   public static ItemResource of(ItemStack stack) {
      if (stack.isEmpty() || stack.getComponentsPatch().isEmpty()) {
         return of(stack.getItem());
      }

      return new ItemResource(stack.copyWithCount(1));
   }

   public static ItemResource of(ItemLike item) {
      Item value = item.asItem();
      return value == Items.AIR ? EMPTY : new ItemResource(new ItemStack(value));
   }

   public static ItemResource of(ItemLike item, DataComponentPatch patch) {
      return of(item.asItem().builtInRegistryHolder(), patch);
   }

   public static ItemResource of(Holder<Item> holder) {
      return of(holder.value());
   }

   public static ItemResource of(Holder<Item> holder, DataComponentPatch patch) {
      if (holder.value() == Items.AIR || patch.isEmpty()) {
         return of(holder.value());
      }

      return new ItemResource(new ItemStack(holder, 1, patch));
   }

   public Item value() {
      return this.innerStack.getItem();
   }

   public Item getItem() {
      return this.value();
   }

   public Holder<Item> typeHolder() {
      return this.innerStack.typeHolder();
   }

   @Override
   public boolean isEmpty() {
      return this.innerStack.isEmpty();
   }

   public boolean matches(ItemStack stack) {
      return ItemStack.isSameItemSameComponents(stack, this.innerStack);
   }

   public boolean is(ItemLike item) {
      return this.innerStack.is(item.asItem());
   }

   public boolean is(net.minecraft.tags.TagKey<Item> tag) {
      return this.innerStack.is(tag);
   }

   /** NeoForge ItemResource#test: whether the stack of this resource satisfies the predicate. */
   public boolean test(java.util.function.Predicate<ItemStack> predicate) {
      return predicate.test(this.innerStack);
   }

   public boolean isComponentsPatchEmpty() {
      return this.innerStack.getComponentsPatch().isEmpty();
   }

   public ItemResource withMergedPatch(DataComponentPatch patch) {
      if (this.isEmpty() || patch.isEmpty()) {
         return this;
      }

      ItemStack stack = this.innerStack.copy();
      stack.applyComponents(patch);
      return of(stack);
   }

   public <D> ItemResource with(DataComponentType<D> type, @Nullable D data) {
      if (this.isEmpty()) {
         return EMPTY;
      }

      if (java.util.Objects.equals(this.get(type), data)) {
         return this;
      }

      ItemStack stack = this.innerStack.copy();
      stack.set(type, data);
      return of(stack);
   }

   public ItemResource without(DataComponentType<?> type) {
      if (this.isEmpty()) {
         return EMPTY;
      }

      if (this.get(type) == null) {
         return this;
      }

      ItemStack stack = this.innerStack.copy();
      stack.remove(type);
      return of(stack);
   }

   @Override
   public DataComponentMap getComponents() {
      return this.innerStack.immutableComponents();
   }

   public DataComponentPatch getComponentsPatch() {
      return this.innerStack.getComponentsPatch();
   }

   public ItemStack toStack(int count) {
      TransferPreconditions.checkNonNegative(count);
      return count == 0 ? ItemStack.EMPTY : this.innerStack.copyWithCount(count);
   }

   public ItemStack toStack() {
      return this.innerStack.copyWithCount(1);
   }

   public int getMaxStackSize() {
      return this.innerStack.getMaxStackSize();
   }

   public Component getHoverName() {
      return this.innerStack.getHoverName();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      return obj instanceof ItemResource other && ItemStack.isSameItemSameComponents(this.innerStack, other.innerStack);
   }

   @Override
   public int hashCode() {
      return ItemStack.hashItemAndComponents(this.innerStack);
   }

   @Override
   public String toString() {
      return this.value() + " [" + this.getComponentsPatch().size() + "]";
   }
}
