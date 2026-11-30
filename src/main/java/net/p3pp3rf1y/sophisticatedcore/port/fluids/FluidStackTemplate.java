package net.p3pp3rf1y.sophisticatedcore.port.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Fluid variant of ItemStackTemplate (NeoForge 26.1 FluidStackTemplate). */
public record FluidStackTemplate(Holder<Fluid> fluid, int amount, DataComponentPatch components) {
	public static final MapCodec<FluidStackTemplate> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			FluidStack.FLUID_HOLDER_CODEC.fieldOf(FluidStack.FIELD_ID).forGetter(FluidStackTemplate::fluid),
			ExtraCodecs.POSITIVE_INT.fieldOf(FluidStack.FIELD_AMOUNT).forGetter(FluidStackTemplate::amount),
			DataComponentPatch.CODEC.optionalFieldOf(FluidStack.FIELD_COMPONENTS, DataComponentPatch.EMPTY).forGetter(FluidStackTemplate::components))
			.apply(i, FluidStackTemplate::new));

	public static final Codec<FluidStackTemplate> CODEC = Codec.withAlternative(MAP_CODEC.codec(), FluidStack.FLUID_HOLDER_CODEC,
			fluid -> new FluidStackTemplate(fluid.value(), FluidType.BUCKET_VOLUME));

	public static final StreamCodec<RegistryFriendlyByteBuf, FluidStackTemplate> STREAM_CODEC = StreamCodec.composite(FluidStack.FLUID_HOLDER_STREAM_CODEC,
			FluidStackTemplate::fluid, ByteBufCodecs.VAR_INT, FluidStackTemplate::amount, DataComponentPatch.STREAM_CODEC, FluidStackTemplate::components,
			FluidStackTemplate::new);

	public FluidStackTemplate {
		if (fluid.is(Fluids.EMPTY.builtInRegistryHolder()) || amount <= 0) {
			throw new IllegalStateException("Fluid must be non-empty");
		}
	}

	public FluidStackTemplate(Holder<Fluid> fluid, int amount) {
		this(fluid, amount, DataComponentPatch.EMPTY);
	}

	public FluidStackTemplate(Fluid fluid, int amount, DataComponentPatch components) {
		this(fluid.builtInRegistryHolder(), amount, components);
	}

	public FluidStackTemplate(Fluid fluid, int amount) {
		this(fluid, amount, DataComponentPatch.EMPTY);
	}

	public static FluidStackTemplate fromNonEmptyStack(FluidStack stack) {
		if (stack.isEmpty()) {
			throw new IllegalStateException("Stack must be non-empty");
		}

		return new FluidStackTemplate(stack.typeHolder(), stack.getAmount(), stack.getComponentsPatch());
	}

	public FluidStackTemplate withAmount(int amount) {
		return this.amount == amount ? this : new FluidStackTemplate(this.fluid, amount, this.components);
	}

	public FluidStack create() {
		return new FluidStack(this.fluid, this.amount, this.components);
	}

	public FluidStack apply(DataComponentPatch additionalPatch) {
		return this.apply(this.amount, additionalPatch);
	}

	public FluidStack apply(int amount, DataComponentPatch additionalPatch) {
		FluidStack stack = new FluidStack(this.fluid, amount, additionalPatch);
		stack.applyComponents(this.components);
		return stack;
	}

	public Holder<Fluid> typeHolder() {
		return this.fluid;
	}
}
