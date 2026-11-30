package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import org.jetbrains.annotations.Nullable;

/** Replacement for NeoForge ItemCapability (context is always an ItemAccess). */
public final class ItemCapability<T> {
   private final Map<Item, BiFunction<ItemStack, ItemAccess, T>> providers = new IdentityHashMap<>();
   private final Registrar<T> registrar;

   private interface Registrar<T> {
      void register(Item item, BiFunction<ItemStack, ItemAccess, T> provider);
   }

   private ItemCapability(Registrar<T> registrar) {
      this.registrar = registrar;
   }

   public static <T, A> ItemCapability<T> create(
      ItemApiLookup<A, ContainerItemContext> lookup, Function<T, A> toFabric, Function<ContainerItemContext, ItemAccess> accessFactory
   ) {
      return new ItemCapability<>(
         (item, provider) -> lookup.registerForItems((stack, context) -> {
            T handler = provider.apply(stack, accessFactory.apply(context));
            return handler == null ? null : toFabric.apply(handler);
         }, item)
      );
   }

   void register(BiFunction<ItemStack, ItemAccess, ? extends T> provider, ItemLike... items) {
      for (ItemLike like : items) {
         Item item = like.asItem();
         BiFunction<ItemStack, ItemAccess, T> erased = (stack, access) -> provider.apply(stack, access);
         this.providers.put(item, erased);
         this.registrar.register(item, erased);
      }
   }

   @Nullable
   public T find(ItemStack stack, ItemAccess access) {
      if (stack.isEmpty()) {
         return null;
      }

      BiFunction<ItemStack, ItemAccess, T> provider = this.providers.get(stack.getItem());
      return provider == null ? null : provider.apply(stack, access);
   }
}
