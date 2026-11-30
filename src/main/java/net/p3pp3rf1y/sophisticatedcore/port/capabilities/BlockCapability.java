package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

/**
 * Replacement for NeoForge BlockCapability. Providers registered by this mod are kept in a local table
 * (so that mod to mod lookups return the original handler objects) and are also published to the matching
 * Fabric API lookup so that other mods can reach them. Queries fall back to the Fabric lookup for foreign blocks.
 */
public final class BlockCapability<T> {
   private final Map<BlockEntityType<?>, BiFunction<BlockEntity, Direction, T>> providers = new HashMap<>();
   private final Bridge<T> bridge;

   private interface Bridge<T> {
      void register(BlockEntityType<?> type, BiFunction<BlockEntity, Direction, T> provider);

      @Nullable
      T find(Level level, BlockPos pos, @Nullable Direction side);
   }

   private BlockCapability(Bridge<T> bridge) {
      this.bridge = bridge;
   }

   public static <T, A> BlockCapability<T> create(BlockApiLookup<A, Direction> lookup, Function<T, A> toFabric, Function<A, T> fromFabric) {
      return new BlockCapability<>(new Bridge<T>() {
         @Override
         public void register(BlockEntityType<?> type, BiFunction<BlockEntity, Direction, T> provider) {
            lookup.registerForBlockEntities((be, side) -> {
               T handler = provider.apply(be, side);
               return handler == null ? null : toFabric.apply(handler);
            }, type);
         }

         @Nullable
         @Override
         public T find(Level level, BlockPos pos, @Nullable Direction side) {
            A api = lookup.find(level, pos, side);
            return api == null ? null : fromFabric.apply(api);
         }
      });
   }

   <B extends BlockEntity> void register(BlockEntityType<B> type, BiFunction<? super B, @Nullable Direction, ? extends T> provider) {
      BiFunction<BlockEntity, Direction, T> erased = (be, side) -> provider.apply((B)be, side);
      this.providers.put(type, erased);
      this.bridge.register(type, erased);
   }

   @Nullable
   public T find(Level level, BlockPos pos, @Nullable Direction side) {
      BlockEntity be = level.getBlockEntity(pos);
      if (be != null) {
         BiFunction<BlockEntity, Direction, T> provider = this.providers.get(be.getType());
         if (provider != null) {
            T handler = provider.apply(be, side);
            if (handler != null) {
               return handler;
            }
         }
      }

      return this.bridge.find(level, pos, side);
   }
}
