package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Replacement for NeoForge EntityCapability. Entities have no Fabric lookup, so providers are purely local. */
public final class EntityCapability<T, C> {
	private final List<BiFunction<Entity, C, T>> providers = new ArrayList<>();

	EntityCapability(BiFunction<Entity, C, T> defaultProvider) {
		this.providers.add(defaultProvider);
	}

	/** Providers registered later are asked first (like NeoForge, where mod providers are consulted before the defaults). */
	@SuppressWarnings("unchecked")
	public <E extends Entity> void register(Class<E> entityClass, BiFunction<? super E, C, ? extends T> provider) {
		this.providers.add(0, (entity, context) -> entityClass.isInstance(entity) ? provider.apply((E) entity, context) : null);
	}

	@Nullable
	public T getCapability(Entity entity, @Nullable C context) {
		for (BiFunction<Entity, C, T> provider : this.providers) {
			T result = provider.apply(entity, context);
			if (result != null) {
				return result;
			}
		}
		return null;
	}
}
