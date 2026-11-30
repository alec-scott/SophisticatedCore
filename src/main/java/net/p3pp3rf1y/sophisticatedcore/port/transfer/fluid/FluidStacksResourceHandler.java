package net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid;

import net.minecraft.core.NonNullList;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.StacksResourceHandler;

/** A tank of fixed-capacity slots, measured in mB. */
public class FluidStacksResourceHandler extends StacksResourceHandler<FluidStack, FluidResource> {
   protected int capacity;

   public FluidStacksResourceHandler(int size, int capacity) {
      super(size, FluidStack.EMPTY, FluidStack.OPTIONAL_CODEC);
      this.capacity = capacity;
   }

   public FluidStacksResourceHandler(NonNullList<FluidStack> stacks, int capacity) {
      super(stacks, FluidStack.EMPTY, FluidStack.OPTIONAL_CODEC);
      this.capacity = capacity;
   }

   // Port addition: direct access for drums keeping their fluid as an item component.
   public FluidStack getStack(int index) {
      return this.stacks.get(index);
   }

   public void setStack(int index, FluidStack stack) {
      this.stacks.set(index, stack);
   }

   public int getCapacity(int index) {
      return this.capacity;
   }

   @Override
   public FluidResource getResourceFrom(FluidStack stack) {
      return FluidResource.of(stack);
   }

   @Override
   public int getAmountFrom(FluidStack stack) {
      return stack.getAmount();
   }

   @Override
   protected FluidStack getStackFrom(FluidResource resource, int amount) {
      return resource.toStack(amount);
   }

   @Override
   protected int getCapacity(int index, FluidResource resource) {
      return this.capacity;
   }

   @Override
   protected FluidStack copyOf(FluidStack stack) {
      return stack.copy();
   }

   @Override
   public boolean matches(FluidStack stack, FluidResource resource) {
      return resource.matches(stack);
   }
}
