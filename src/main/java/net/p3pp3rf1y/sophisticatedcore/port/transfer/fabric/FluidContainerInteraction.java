package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Port addition: fill and empty a block's tank with a bucket or any other fluid container item,
 * through Fabric's standard {@link FluidStorageUtil#interactWithFluidStorage}. Upstream drums had no bucket handling.
 */
public final class FluidContainerInteraction {
   private FluidContainerInteraction() {
   }

   /** Returns true if the held item moved fluid into or out of the block. */
   public static boolean interact(Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, hit.getDirection());
      return storage != null && FluidStorageUtil.interactWithFluidStorage(storage, player, hand);
   }
}
