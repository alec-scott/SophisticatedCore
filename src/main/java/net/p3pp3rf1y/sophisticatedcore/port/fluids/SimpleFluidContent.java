package net.p3pp3rf1y.sophisticatedcore.port.fluids;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

/** Stock data component class holding a FluidStack (NeoForge SimpleFluidContent). A data component type must be registered to use it. */
public class SimpleFluidContent implements DataComponentGetter {
	public static final SimpleFluidContent EMPTY = new SimpleFluidContent(FluidStack.EMPTY);
	public static final Codec<SimpleFluidContent> CODEC = FluidStack.OPTIONAL_CODEC.xmap(SimpleFluidContent::new, content -> content.fluidStack);
	public static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidContent> STREAM_CODEC = FluidStack.OPTIONAL_STREAM_CODEC.map(SimpleFluidContent::new,
			content -> content.fluidStack);

	private final FluidStack fluidStack;

	private SimpleFluidContent(FluidStack fluidStack) {
		this.fluidStack = fluidStack;
	}

	public static SimpleFluidContent copyOf(FluidStack fluidStack) {
		return fluidStack.isEmpty() ? EMPTY : new SimpleFluidContent(fluidStack.copy());
	}

	public FluidStack copy() {
		return this.fluidStack.copy();
	}

	public boolean isEmpty() {
		return this.fluidStack.isEmpty();
	}

	public Fluid getFluid() {
		return this.fluidStack.getFluid();
	}

	public Holder<Fluid> getFluidHolder() {
		return this.fluidStack.typeHolder();
	}

	public boolean is(TagKey<Fluid> tag) {
		return this.fluidStack.is(tag);
	}

	public boolean is(Fluid fluid) {
		return this.fluidStack.is(fluid);
	}

	public int getAmount() {
		return this.fluidStack.getAmount();
	}

	public boolean matches(FluidStack other) {
		return FluidStack.matches(this.fluidStack, other);
	}

	public boolean isSameFluid(FluidStack other) {
		return FluidStack.isSameFluid(this.fluidStack, other);
	}

	public boolean isSameFluidSameComponents(FluidStack other) {
		return FluidStack.isSameFluidSameComponents(this.fluidStack, other);
	}

	public boolean isSameFluidSameComponents(SimpleFluidContent content) {
		return this.isSameFluidSameComponents(content.fluidStack);
	}

	@Override
	@Nullable
	public <T> T get(DataComponentType<? extends T> type) {
		return this.fluidStack.get(type);
	}

	public DataComponentMap getComponents() {
		return this.fluidStack.getComponents();
	}

	@Override
	public boolean equals(Object obj) {
		return this == obj || obj instanceof SimpleFluidContent o && FluidStack.matches(this.fluidStack, o.fluidStack);
	}

	@Override
	public int hashCode() {
		return FluidStack.hashFluidAndComponents(this.fluidStack);
	}
}
