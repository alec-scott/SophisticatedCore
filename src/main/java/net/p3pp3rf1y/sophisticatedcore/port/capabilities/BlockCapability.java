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
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Replacement for NeoForge BlockCapability (context is the side). Providers registered by this mod are kept in a local
 * table (so that mod to mod lookups return the original handler objects) and are also published to the matching
 * Fabric API lookup so that other mods can reach them. Queries fall back to the Fabric lookup for foreign blocks.
 */
public final class BlockCapability<T, C> {
	private final Map<BlockEntityType<?>, BiFunction<BlockEntity, C, T>> providers = new HashMap<>();
	private final Bridge<T, C> bridge;

	private interface Bridge<T, C> {
		void register(BlockEntityType<?> type, BiFunction<BlockEntity, C, T> provider);

		@Nullable
		T find(Level level, BlockPos pos, @Nullable C side);
	}

	private BlockCapability(Bridge<T, C> bridge) {
		this.bridge = bridge;
	}

	public static <T, A> BlockCapability<T, @Nullable Direction> createSided(BlockApiLookup<A, Direction> lookup, Function<T, A> toFabric,
			Function<A, T> fromFabric) {
		return new BlockCapability<>(new Bridge<T, Direction>() {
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

	@SuppressWarnings("unchecked")
	<B extends BlockEntity> void register(BlockEntityType<B> type, BiFunction<? super B, @Nullable C, ? extends T> provider) {
		BiFunction<BlockEntity, C, T> erased = (be, side) -> provider.apply((B) be, side);
		this.providers.put(type, erased);
		this.bridge.register(type, erased);
	}

	@Nullable
	public T getCapability(Level level, BlockPos pos, @Nullable C context) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be != null) {
			BiFunction<BlockEntity, C, T> provider = this.providers.get(be.getType());
			if (provider != null) {
				T handler = provider.apply(be, context);
				if (handler != null) {
					return handler;
				}
			}
		}

		return this.bridge.find(level, pos, context);
	}

	@Nullable
	public T getCapability(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, @Nullable C context) {
		if (blockEntity != null) {
			BiFunction<BlockEntity, C, T> provider = this.providers.get(blockEntity.getType());
			if (provider != null) {
				T handler = provider.apply(blockEntity, context);
				if (handler != null) {
					return handler;
				}
			}
			return this.bridge.find(level, pos, context);
		}
		return this.getCapability(level, pos, context);
	}
}
