package net.p3pp3rf1y.sophisticatedcore.port.component;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge MutableDataComponentHolder. Vanilla ItemStack does not implement it here (no injected interface), use {@link #of(ItemStack)}.
 */
public interface MutableDataComponentHolder extends DataComponentHolder {
	@Nullable
	<T> T set(DataComponentType<T> type, @Nullable T value);

	@Nullable
	<T> T remove(DataComponentType<? extends T> type);

	static MutableDataComponentHolder of(ItemStack stack) {
		return new MutableDataComponentHolder() {
			@Override
			public net.minecraft.core.component.DataComponentMap getComponents() {
				return stack.getComponents();
			}

			@Override
			public <T> T set(DataComponentType<T> type, T value) {
				return stack.set(type, value);
			}

			@Override
			public <T> T remove(DataComponentType<? extends T> type) {
				return stack.remove(type);
			}
		};
	}
}
