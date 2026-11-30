package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import org.jetbrains.annotations.Nullable;

/** Shim with the same call shape as NeoForge RegisterCapabilitiesEvent. */
public final class RegisterCapabilitiesEvent {
	public <T extends BlockEntity, H> void registerBlockEntity(BlockCapability<H, @Nullable Direction> capability, BlockEntityType<T> type,
			BiFunction<? super T, @Nullable Direction, ? extends H> provider) {
		capability.register(type, provider);
	}

	public <H> void registerItem(ItemCapability<H, ItemAccess> capability, BiFunction<ItemStack, ItemAccess, ? extends H> provider, ItemLike... items) {
		capability.register(provider, items);
	}

	public <E extends Entity, H, C> void registerEntity(EntityCapability<H, C> capability, Class<E> entityClass, BiFunction<? super E, C, ? extends H> provider) {
		capability.register(entityClass, provider);
	}
}
