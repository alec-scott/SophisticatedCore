package net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid;

import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;

public final class FluidUtil {
   private FluidUtil() {
   }

   public static FluidStack getStack(ResourceHandler<FluidResource> handler, int index) {
      FluidResource resource = handler.getResource(index);
      return resource.isEmpty() ? FluidStack.EMPTY : resource.toStack(handler.getAmountAsInt(index));
   }
}
