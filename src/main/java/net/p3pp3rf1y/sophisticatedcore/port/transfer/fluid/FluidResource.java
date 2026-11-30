package net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.TransferPreconditions;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;

/** An immutable fluid type plus data components, without an amount. */
public final class FluidResource implements Resource {
   public static final FluidResource EMPTY = new FluidResource(Fluids.EMPTY, DataComponentPatch.EMPTY);
   public static final Codec<FluidResource> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("id").forGetter(FluidResource::getFluid),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidResource::getComponentsPatch)
         )
         .apply(i, FluidResource::of)
   );
   public static final Codec<FluidResource> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
      .xmap(optional -> optional.orElse(EMPTY), resource -> resource.isEmpty() ? Optional.empty() : Optional.of(resource));
   private final Fluid fluid;
   private final DataComponentPatch patch;

   private FluidResource(Fluid fluid, DataComponentPatch patch) {
      this.fluid = fluid;
      this.patch = patch;
   }

   public static FluidResource of(FluidStack stack) {
      return stack.isEmpty() ? EMPTY : of(stack.getFluid(), stack.getComponentsPatch());
   }

   public static FluidResource of(Fluid fluid) {
      return fluid == Fluids.EMPTY ? EMPTY : new FluidResource(fluid, DataComponentPatch.EMPTY);
   }

   public static FluidResource of(Fluid fluid, DataComponentPatch patch) {
      return fluid == Fluids.EMPTY ? EMPTY : new FluidResource(fluid, patch);
   }

   public Fluid value() {
      return this.fluid;
   }

   public Fluid getFluid() {
      return this.fluid;
   }

   @Override
   public boolean isEmpty() {
      return this.fluid == Fluids.EMPTY;
   }

   public DataComponentPatch getComponentsPatch() {
      return this.patch;
   }

   public boolean isComponentsPatchEmpty() {
      return this.patch.isEmpty();
   }

   public boolean is(net.minecraft.tags.TagKey<Fluid> tag) {
      return this.fluid.builtInRegistryHolder().is(tag);
   }

   public boolean is(Fluid fluid) {
      return this.fluid == fluid;
   }

   public boolean matches(FluidStack stack) {
      return stack.getFluid() == this.fluid && (this.isEmpty() || stack.getComponentsPatch().equals(this.patch));
   }

   public FluidStack toStack(int amount) {
      TransferPreconditions.checkNonNegative(amount);
      return amount == 0 || this.isEmpty() ? FluidStack.EMPTY : new FluidStack(this.fluid, amount, this.patch);
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof FluidResource other && this.fluid == other.fluid && this.patch.equals(other.patch);
   }

   @Override
   public int hashCode() {
      return 31 * System.identityHashCode(this.fluid) + this.patch.hashCode();
   }

   @Override
   public String toString() {
      return BuiltInRegistries.FLUID.getKey(this.fluid) + " [" + this.patch.size() + "]";
   }
}
