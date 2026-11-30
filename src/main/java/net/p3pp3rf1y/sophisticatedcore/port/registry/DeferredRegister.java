package net.p3pp3rf1y.sophisticatedcore.port.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Eagerly registering stand-in for NeoForge DeferredRegister. */
public class DeferredRegister<T> {
   protected final Registry<T> registry;
   protected final String namespace;
   private final List<DeferredHolder<T, ? extends T>> entries = new ArrayList<>();


   protected DeferredRegister(Registry<T> registry, String namespace) {
      this.registry = registry;
      this.namespace = namespace;
   }

   public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
      return new DeferredRegister<>(registry, namespace);
   }

   @SuppressWarnings("unchecked")
   public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
      Registry<T> registry = (Registry<T>)BuiltInRegistries.REGISTRY.getValue(key.identifier());
      if (registry == null) {
         throw new IllegalArgumentException("Unknown registry " + key);
      }

      return new DeferredRegister<>(registry, namespace);
   }

   public static Blocks createBlocks(String namespace) {
      return new Blocks(namespace);
   }

   public static Entities createEntities(String namespace) {
      return new Entities(namespace);
   }

   /** Everything registered through this register so far (NeoForge DeferredRegister#getEntries). */
   public Collection<DeferredHolder<T, ? extends T>> getEntries() {
      return Collections.unmodifiableList(this.entries);
   }

   protected <I extends T, H extends DeferredHolder<T, I>> H track(H holder) {
      this.entries.add(holder);
      return holder;
   }

   public static Items createItems(String namespace) {
      return new Items(namespace);
   }

   /** NeoForge registry alias: lookups of the old name resolve to the new one (see MixinMappedRegistry). */
   public void addAlias(Identifier from, Identifier to) {
      RegistryAliases.add(this.registry.key(), from, to);
   }

   protected ResourceKey<T> keyFor(String name) {
      return ResourceKey.create(this.registry.key(), Identifier.fromNamespaceAndPath(this.namespace, name));
   }

   public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
      ResourceKey<T> key = this.keyFor(name);
      I value = Registry.register(this.registry, key, supplier.get());
      return this.track(new DeferredHolder<>(key, value));
   }

   public static class Blocks extends DeferredRegister<Block> {
      protected Blocks(String namespace) {
         super(BuiltInRegistries.BLOCK, namespace);
      }

      public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> factory) {
         return this.registerBlock(name, factory, BlockBehaviour.Properties::of);
      }

      public <B extends Block> DeferredBlock<B> registerBlock(
         String name, Function<BlockBehaviour.Properties, ? extends B> factory, Supplier<BlockBehaviour.Properties> properties
      ) {
         ResourceKey<Block> key = this.keyFor(name);
         B value = Registry.register(this.registry, key, factory.apply(properties.get().setId(key)));
         return this.track(new DeferredBlock<>(key, value));
      }
   }

   public static class Items extends DeferredRegister<Item> {
      protected Items(String namespace) {
         super(BuiltInRegistries.ITEM, namespace);
      }

      public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> factory) {
         return this.registerItem(name, factory, Item.Properties::new);
      }

      public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> factory, Supplier<Item.Properties> properties) {
         ResourceKey<Item> key = this.keyFor(name);
         I value = Registry.register(this.registry, key, factory.apply(properties.get().setId(key)));
         return this.track(new DeferredItem<>(key, value));
      }
   }

   public static class Entities extends DeferredRegister<EntityType<?>> {
      protected Entities(String namespace) {
         super(BuiltInRegistries.ENTITY_TYPE, namespace);
      }

      public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory,
         MobCategory category, UnaryOperator<EntityType.Builder<E>> customizer) {
         ResourceKey<EntityType<?>> key = this.keyFor(name);
         EntityType<E> type = Registry.register(this.registry, key, customizer.apply(EntityType.Builder.of(factory, category)).build(key));
         return this.track(new DeferredHolder<>(key, type));
      }

      public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name, EntityType.EntityFactory<E> factory,
         MobCategory category) {
         return this.registerEntityType(name, factory, category, UnaryOperator.identity());
      }
   }
}
