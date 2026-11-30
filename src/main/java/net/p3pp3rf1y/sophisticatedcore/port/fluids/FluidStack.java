package net.p3pp3rf1y.sophisticatedcore.port.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/** A fluid, an amount in mB and data components (NeoForge 26.1 FluidStack shape). Components have no per fluid defaults on Fabric. */
public final class FluidStack implements DataComponentGetter {
	public static final String FIELD_ID = "id";
	public static final String FIELD_AMOUNT = "amount";
	public static final String FIELD_COMPONENTS = "components";
	public static final Codec<Holder<Fluid>> FLUID_HOLDER_CODEC = BuiltInRegistries.FLUID.holderByNameCodec()
			.validate(fluid -> fluid.is(Fluids.EMPTY.builtInRegistryHolder()) ? DataResult.error(() -> "Fluid must not be minecraft:empty") : DataResult.success(fluid));
	public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Fluid>> FLUID_HOLDER_STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.FLUID);

	public static final MapCodec<FluidStack> MAP_CODEC = MapCodec.recursive("FluidStack",
			c -> RecordCodecBuilder.mapCodec(instance -> instance.group(FLUID_HOLDER_CODEC.fieldOf(FIELD_ID).forGetter(FluidStack::typeHolder),
					ExtraCodecs.POSITIVE_INT.fieldOf(FIELD_AMOUNT).forGetter(FluidStack::getAmount),
					DataComponentPatch.CODEC.optionalFieldOf(FIELD_COMPONENTS, DataComponentPatch.EMPTY).forGetter(stack -> stack.components.asPatch()))
					.apply(instance, FluidStack::new)));
	public static final Codec<FluidStack> CODEC = Codec.lazyInitialized(MAP_CODEC::codec);

	public static Codec<FluidStack> fixedAmountCodec(int amount) {
		return Codec.lazyInitialized(() -> RecordCodecBuilder.create(instance -> instance.group(FLUID_HOLDER_CODEC.fieldOf(FIELD_ID).forGetter(FluidStack::typeHolder),
				DataComponentPatch.CODEC.optionalFieldOf(FIELD_COMPONENTS, DataComponentPatch.EMPTY).forGetter(stack -> stack.components.asPatch()))
				.apply(instance, (holder, patch) -> new FluidStack(holder, amount, patch))));
	}

	public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
			.xmap(optional -> optional.orElse(FluidStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<>() {
		@Override
		public FluidStack decode(RegistryFriendlyByteBuf buf) {
			int amount = buf.readVarInt();
			if (amount <= 0) {
				return FluidStack.EMPTY;
			}
			Holder<Fluid> holder = FLUID_HOLDER_STREAM_CODEC.decode(buf);
			DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(buf);
			return new FluidStack(holder, amount, patch);
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
			if (stack.isEmpty()) {
				buf.writeVarInt(0);
			} else {
				buf.writeVarInt(stack.getAmount());
				FLUID_HOLDER_STREAM_CODEC.encode(buf, stack.typeHolder());
				DataComponentPatch.STREAM_CODEC.encode(buf, stack.components.asPatch());
			}
		}
	};
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public FluidStack decode(RegistryFriendlyByteBuf buf) {
			FluidStack stack = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
			if (stack.isEmpty()) {
				throw new DecoderException("Empty FluidStack not allowed");
			}
			return stack;
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
			if (stack.isEmpty()) {
				throw new EncoderException("Empty FluidStack not allowed");
			}
			FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
		}
	};

	public static final FluidStack EMPTY = new FluidStack((Void) null);

	private int amount;
	@Nullable
	private final Holder<Fluid> fluid;
	private final PatchedDataComponentMap components;

	public FluidStack(Fluid fluid, int amount, DataComponentPatch patch) {
		this(fluid.builtInRegistryHolder(), amount, patch);
	}

	public FluidStack(Fluid fluid, int amount) {
		this(fluid, amount, DataComponentPatch.EMPTY);
	}

	public FluidStack(Holder<Fluid> fluid, int amount) {
		this(fluid, amount, DataComponentPatch.EMPTY);
	}

	public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch patch) {
		this(fluid, amount, PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch));
	}

	private FluidStack(Holder<Fluid> fluid, int amount, PatchedDataComponentMap components) {
		this.fluid = fluid;
		this.amount = amount;
		this.components = components;
	}

	private FluidStack(@Nullable Void unused) {
		this.fluid = null;
		this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
	}

	@Override
	@Nullable
	public <T> T get(DataComponentType<? extends T> type) {
		return this.getComponents().get(type);
	}

	public DataComponentMap getComponents() {
		return this.isEmpty() ? DataComponentMap.EMPTY : this.components;
	}

	public DataComponentPatch getComponentsPatch() {
		return !this.isEmpty() ? this.components.asPatch() : DataComponentPatch.EMPTY;
	}

	public DataComponentMap immutableComponents() {
		return !this.isEmpty() ? this.components.toImmutableMap() : DataComponentMap.EMPTY;
	}

	public boolean isComponentsPatchEmpty() {
		return this.isEmpty() || this.components.asPatch().isEmpty();
	}

	public boolean isEmpty() {
		return this == EMPTY || this.fluid == null || this.fluid.value().isSame(Fluids.EMPTY) || this.amount <= 0;
	}

	public FluidStack split(int amount) {
		int i = Math.min(amount, this.getAmount());
		FluidStack fluidStack = this.copyWithAmount(i);
		this.shrink(i);
		return fluidStack;
	}

	public FluidStack copyAndClear() {
		if (this.isEmpty()) {
			return EMPTY;
		}
		FluidStack fluidStack = this.copy();
		this.setAmount(0);
		return fluidStack;
	}

	public Fluid getFluid() {
		return this.typeHolder().value();
	}

	public Holder<Fluid> typeHolder() {
		return this.isEmpty() ? Fluids.EMPTY.builtInRegistryHolder() : this.fluid;
	}

	public boolean is(Fluid fluid) {
		return this.getFluid() == fluid;
	}

	public boolean is(TagKey<Fluid> tag) {
		return this.typeHolder().is(tag);
	}

	public boolean is(Holder<Fluid> holder) {
		return this.typeHolder().is(holder);
	}

	public boolean is(HolderSet<Fluid> holders) {
		return holders.contains(this.typeHolder());
	}

	public boolean is(Predicate<Holder<Fluid>> holderPredicate) {
		return holderPredicate.test(this.typeHolder());
	}

	public FluidStack copy() {
		if (this.isEmpty()) {
			return EMPTY;
		}
		return new FluidStack(this.typeHolder(), this.amount(), this.components.copy());
	}

	public FluidStack copyWithAmount(int amount) {
		if (this.isEmpty()) {
			return EMPTY;
		}
		FluidStack fluidStack = this.copy();
		fluidStack.setAmount(amount);
		return fluidStack;
	}

	public FluidStack transmuteCopy(Fluid newFluid) {
		return this.transmuteCopy(newFluid, this.amount());
	}

	public FluidStack transmuteCopy(Fluid newFluid, int newAmount) {
		return this.isEmpty() ? EMPTY : new FluidStack(newFluid, newAmount, this.components.asPatch());
	}

	public static boolean matches(FluidStack first, FluidStack second) {
		if (first == second) {
			return true;
		}
		return first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
	}

	public static boolean matches(FluidStack a, @Nullable FluidStackTemplate b) {
		if (b == null) {
			return a.isEmpty();
		}
		return a.amount() == b.amount() && isSameFluidSameComponents(a, b);
	}

	public static boolean isSameFluid(FluidStack first, FluidStack second) {
		return first.is(second.getFluid());
	}

	public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
		if (!first.is(second.getFluid())) {
			return false;
		}
		return first.isEmpty() && second.isEmpty() || Objects.equals(first.components, second.components);
	}

	public static boolean isSameFluid(FluidStack a, @Nullable FluidStackTemplate b) {
		return b == null ? a.isEmpty() : a.is(b.fluid());
	}

	public static boolean isSameFluidSameComponents(FluidStack a, @Nullable FluidStackTemplate b) {
		if (a.isEmpty() || b == null) {
			return a.isEmpty() == (b == null);
		}
		return a.is(b.fluid()) && a.components.asPatch().equals(b.components());
	}

	public static MapCodec<FluidStack> lenientOptionalFieldOf(String fieldName) {
		return CODEC.lenientOptionalFieldOf(fieldName).xmap(optional -> optional.orElse(EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
	}

	public static int hashFluidAndComponents(@Nullable FluidStack stack) {
		if (stack != null) {
			int i = 31 + stack.getFluid().hashCode();
			return 31 * i + stack.getComponents().hashCode();
		}
		return 0;
	}

	@Override
	public String toString() {
		return this.getAmount() + " " + this.getFluid();
	}

	@Nullable
	public <T> T set(DataComponentType<T> type, @Nullable T component) {
		return this.components.set(type, component);
	}

	@Nullable
	public <T> T set(TypedDataComponent<T> value) {
		return this.components.set(value);
	}

	@Nullable
	public <T> T remove(DataComponentType<? extends T> type) {
		return this.components.remove(type);
	}

	public void applyComponents(DataComponentPatch patch) {
		this.components.applyPatch(patch);
	}

	public void applyComponents(DataComponentMap components) {
		this.components.setAll(components);
	}

	/** The display name of the fluid (Fabric FluidVariantAttributes name, which is the fluid_type translation for modded fluids). */
	public Component getHoverName() {
		return FluidVariantAttributes.getName(FluidVariant.of(this.getFluid(), this.getComponentsPatch()));
	}

	public int amount() {
		return this.isEmpty() ? 0 : this.amount;
	}

	public int getAmount() {
		return this.amount();
	}

	public void setAmount(int amount) {
		this.amount = amount;
	}

	public void limitSize(int amount) {
		if (!this.isEmpty() && this.getAmount() > amount) {
			this.setAmount(amount);
		}
	}

	public void grow(int addedAmount) {
		this.setAmount(this.getAmount() + addedAmount);
	}

	public void shrink(int removedAmount) {
		this.grow(-removedAmount);
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof FluidStack other && matches(this, other);
	}

	@Override
	public int hashCode() {
		return 31 * hashFluidAndComponents(this) + this.getAmount();
	}
}
