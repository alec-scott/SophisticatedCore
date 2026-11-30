package net.p3pp3rf1y.sophisticatedcore.port.client.fluid;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;

/** NeoForge FluidTintSource: a BlockTintSource that is also used to tint fluid stacks. */
public interface FluidTintSource extends BlockTintSource {
	int color(FluidState state);

	default int colorInWorld(FluidState fluidState, BlockState blockState, BlockAndTintGetter level, BlockPos pos) {
		return this.color(fluidState);
	}

	default int colorAsStack(FluidStack stack) {
		return this.color(stack.getFluid().defaultFluidState());
	}

	@Override
	default int color(BlockState state) {
		return this.color(state.getFluidState());
	}

	@Override
	default int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
		return this.colorInWorld(state.getFluidState(), state, level, pos);
	}
}
