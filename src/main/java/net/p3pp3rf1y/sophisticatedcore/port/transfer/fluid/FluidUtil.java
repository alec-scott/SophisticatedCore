package net.p3pp3rf1y.sophisticatedcore.port.transfer.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedcore.port.capabilities.Capabilities;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandlerUtil;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.ResourceStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidType;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public final class FluidUtil {
	private FluidUtil() {
	}

	public static FluidStack getStack(ResourceHandler<FluidResource> handler, int index) {
		FluidResource resource = handler.getResource(index);
		return resource.isEmpty() ? FluidStack.EMPTY : resource.toStack(handler.getAmountAsInt(index));
	}

	/** See NeoForge FluidUtil#tryPlaceFluid: extracts one bucket from the handler and places it in the level when that works. */
	public static FluidStack tryPlaceFluid(@Nullable ResourceHandler<FluidResource> source, @Nullable Player player, Level level, InteractionHand hand,
			BlockPos pos) {
		return tryPlaceFluid(source, player, level, pos, false, null);
	}

	public static FluidStack tryPlaceFluid(@Nullable ResourceHandler<FluidResource> source, @Nullable Player player, Level level, BlockPos pos,
			boolean validatePlaced, @Nullable TransactionContext transaction) {
		if (source == null) {
			return FluidStack.EMPTY;
		}
		int size = source.size();
		for (int index = 0; index < size; ++index) {
			FluidResource resource = source.getResource(index);
			if (resource.isEmpty()) {
				continue;
			}
			try (Transaction tx = Transaction.open(transaction)) {
				int amount = source.extract(index, resource, FluidType.BUCKET_VOLUME, tx);
				if (amount != FluidType.BUCKET_VOLUME) {
					continue;
				}
				// Managed to extract 1 bucket, try to place it!
				if (tryPlaceFluid(resource, player, level, pos, validatePlaced)) {
					tx.commit();
					return resource.toStack(FluidType.BUCKET_VOLUME);
				}
			}
		}
		return FluidStack.EMPTY;
	}

	/**
	 * See NeoForge FluidUtil#interactWithFluidHandler: a player holding a fluid item right-clicks a fluid handler block. First tries to fill the item
	 * from the block, if that fails it tries to drain the item into the block.
	 */
	public static boolean interactWithFluidHandler(Player player, InteractionHand hand, Level level, BlockPos pos, @Nullable Direction side) {
		ResourceHandler<FluidResource> fluidHandler = Capabilities.Fluid.BLOCK.getCapability(level, pos, side);
		return fluidHandler != null && interactWithFluidHandler(player, hand, pos, fluidHandler);
	}

	public static boolean interactWithFluidHandler(Player player, InteractionHand hand, @Nullable BlockPos pos, ResourceHandler<FluidResource> handler) {
		ItemAccess itemAccess = ItemAccess.forPlayerInteraction(player, hand);
		ResourceHandler<FluidResource> handHandler = itemAccess.getCapability(Capabilities.Fluid.ITEM);
		if (handHandler == null) {
			return false;
		}

		return moveWithSound(handler, handHandler, player.level(), pos, player, true) != null
				|| moveWithSound(handHandler, handler, player.level(), pos, player, false) != null;
	}

	@Nullable
	private static ResourceStack<FluidResource> moveWithSound(ResourceHandler<FluidResource> from, ResourceHandler<FluidResource> to, Level level,
			@Nullable BlockPos pos, Player player, boolean pickup) {
		try (Transaction tx = Transaction.openRoot()) {
			ResourceStack<FluidResource> moved = ResourceHandlerUtil.moveFirst(from, to, fr -> true, Integer.MAX_VALUE, tx);
			if (moved != null) {
				tx.commit();
				Vec3 position = pos != null ? Vec3.atCenterOf(pos) : new Vec3(player.getX(), player.getY() + 0.5, player.getZ());
				triggerSoundAndGameEvent(moved.resource(), level, position, player, pickup);
			}
			return moved;
		}
	}

	/** See NeoForge FluidUtil#triggerSoundAndGameEvent. */
	public static void triggerSoundAndGameEvent(FluidResource resource, Level level, Vec3 position, @Nullable Player player, boolean pickup) {
		FluidVariant variant = FluidVariant.of(resource.getFluid(), resource.getComponentsPatch());
		SoundEvent soundEvent = pickup ? FluidVariantAttributes.getFillSound(variant) : FluidVariantAttributes.getEmptySound(variant);
		if (soundEvent != null) {
			level.playSound(null, position.x, position.y, position.z, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		level.gameEvent(player, pickup ? GameEvent.FLUID_PICKUP : GameEvent.FLUID_PLACE, position);
	}

	public static boolean tryPlaceFluid(FluidResource resource, @Nullable Player player, Level level, InteractionHand hand, BlockPos pos) {
		return tryPlaceFluid(resource, player, level, pos, false);
	}

	/** Modeled after BucketItem#emptyContents, like NeoForge FluidUtil#tryPlaceFluid. */
	public static boolean tryPlaceFluid(FluidResource resource, @Nullable Player player, Level level, BlockPos pos, boolean validatePlaced) {
		if (resource.isEmpty()) {
			return false;
		}

		// check that we can place the fluid at the destination
		BlockState destBlockState = level.getBlockState(pos);
		boolean isDestReplaceable = destBlockState.canBeReplaced(resource.getFluid());
		boolean canDestContainFluid = destBlockState.getBlock() instanceof LiquidBlockContainer lbc
				&& lbc.canPlaceLiquid(player, level, pos, destBlockState, resource.getFluid());
		if (!destBlockState.isAir() && !isDestReplaceable && !canDestContainFluid) {
			return false; // Non-air unreplaceable block. We can't put fluid here.
		}

		if (level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES, pos)
				&& resource.getFluid().is(FluidTags.WATER)) {
			level.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
			for (int i = 0; i < 8; ++i) {
				level.addParticle(ParticleTypes.LARGE_SMOKE, pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(), 0.0D, 0.0D, 0.0D);
			}
			return true;
		}

		if (canDestContainFluid) {
			LiquidBlockContainer lbc = (LiquidBlockContainer) destBlockState.getBlock();
			if (!lbc.placeLiquid(level, pos, destBlockState, resource.getFluid().defaultFluidState()) && validatePlaced) {
				return false;
			}
		} else {
			// Destroy the existing state on fluid placement
			if (!level.isClientSide() && isDestReplaceable && !destBlockState.liquid()) {
				level.destroyBlock(pos, true);
			}
			BlockState state = resource.getFluid().defaultFluidState().createLegacyBlock();
			level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);
		}
		SoundEvent sound = FluidVariantAttributes.getEmptySound(FluidVariant.of(resource.getFluid(), resource.getComponentsPatch()));
		level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
		return true;
	}
}
