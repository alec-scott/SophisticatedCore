package net.p3pp3rf1y.sophisticatedcore.port.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** A fluid, an amount in mB and optional data components. */
public final class FluidStack {
   public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("id").forGetter(FluidStack::getFluid),
            ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
         )
         .apply(i, FluidStack::new)
   );
   public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
      .xmap(optional -> optional.orElse(EMPTY()), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
   private static final FluidStack EMPTY_STACK = new FluidStack(Fluids.EMPTY, 0, DataComponentPatch.EMPTY);
   public static final FluidStack EMPTY = EMPTY_STACK;
   private final Fluid fluid;
   private int amount;
   private final DataComponentPatch components;

   private static FluidStack EMPTY() {
      return EMPTY_STACK;
   }

   public FluidStack(Fluid fluid, int amount) {
      this(fluid, amount, DataComponentPatch.EMPTY);
   }

   public FluidStack(Fluid fluid, int amount, DataComponentPatch components) {
      this.fluid = fluid;
      this.amount = amount;
      this.components = components;
   }

   public boolean isEmpty() {
      return this.fluid == Fluids.EMPTY || this.amount <= 0;
   }

   public Fluid getFluid() {
      return this.isEmpty() ? Fluids.EMPTY : this.fluid;
   }

   public int amount() {
      return this.getAmount();
   }

   public int getAmount() {
      return this.isEmpty() ? 0 : this.amount;
   }

   public void setAmount(int amount) {
      this.amount = amount;
   }

   public void grow(int amount) {
      this.amount += amount;
   }

   public void shrink(int amount) {
      this.amount -= amount;
   }

   public DataComponentPatch getComponentsPatch() {
      return this.components;
   }

   public boolean isComponentsPatchEmpty() {
      return this.components.isEmpty();
   }

   public FluidStack copy() {
      return this.isEmpty() ? EMPTY : new FluidStack(this.fluid, this.amount, this.components);
   }

   public FluidStack copyWithAmount(int amount) {
      return this.isEmpty() || amount <= 0 ? EMPTY : new FluidStack(this.fluid, amount, this.components);
   }

   public static boolean isSameFluid(FluidStack a, FluidStack b) {
      return a.getFluid() == b.getFluid();
   }

   public static boolean isSameFluidSameComponents(FluidStack a, FluidStack b) {
      if (a == b) {
         return true;
      }

      return a.getFluid() == b.getFluid() && (a.isEmpty() || a.components.equals(b.components));
   }

   @Override
   public String toString() {
      return this.getAmount() + "x " + BuiltInRegistries.FLUID.getKey(this.getFluid());
   }
}
