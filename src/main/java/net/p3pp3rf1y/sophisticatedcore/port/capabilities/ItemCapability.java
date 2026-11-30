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
import net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric.ItemAccessContext;
import org.jetbrains.annotations.Nullable;

/**
 * Replacement for NeoForge ItemCapability (context is always an ItemAccess). Providers registered by this mod are kept
 * locally and published to the Fabric ItemApiLookup; items of other mods are found through that lookup, using the
 * given ItemAccess as the container context.
 */
public final class ItemCapability<T, C> {
	private final Map<Item, BiFunction<ItemStack, C, T>> providers = new IdentityHashMap<>();
	private final Registrar<T, C> registrar;
	private final BiFunction<ItemStack, C, T> fabricFallback;

	private interface Registrar<T, C> {
		void register(Item item, BiFunction<ItemStack, C, T> provider);
	}

	private ItemCapability(Registrar<T, C> registrar, BiFunction<ItemStack, C, T> fabricFallback) {
		this.registrar = registrar;
		this.fabricFallback = fabricFallback;
	}

	public static <T, A> ItemCapability<T, ItemAccess> create(ItemApiLookup<A, ContainerItemContext> lookup, Function<T, A> toFabric, Function<A, T> fromFabric,
			Function<ContainerItemContext, ItemAccess> accessFactory) {
		return new ItemCapability<>((item, provider) -> lookup.registerForItems((stack, context) -> {
			T handler = provider.apply(stack, accessFactory.apply(context));
			return handler == null ? null : toFabric.apply(handler);
		}, item), (stack, access) -> {
			A api = lookup.find(stack, ItemAccessContext.of(access));
			return api == null ? null : fromFabric.apply(api);
		});
	}

	void register(BiFunction<ItemStack, C, ? extends T> provider, ItemLike... items) {
		for (ItemLike like : items) {
			Item item = like.asItem();
			BiFunction<ItemStack, C, T> erased = (stack, access) -> provider.apply(stack, access);
			this.providers.put(item, erased);
			this.registrar.register(item, erased);
		}
	}

	@Nullable
	public T getCapability(ItemStack stack, C context) {
		if (stack.isEmpty()) {
			return null;
		}

		BiFunction<ItemStack, C, T> provider = this.providers.get(stack.getItem());
		if (provider != null) {
			T result = provider.apply(stack, context);
			if (result != null) {
				return result;
			}
		}
		return this.fabricFallback.apply(stack, context);
	}
}
