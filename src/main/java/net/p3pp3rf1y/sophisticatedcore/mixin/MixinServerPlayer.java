package net.p3pp3rf1y.sophisticatedcore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.p3pp3rf1y.sophisticatedcore.port.extension.IMenuProviderExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge: MenuProvider#shouldTriggerClientSideContainerClosingOnOpen decides whether the client is told to close the open container. */
@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {
	@WrapOperation(method = "openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;closeContainer()V"))
	private void sophisticatedcore$closeContainer(ServerPlayer player, Operation<Void> original, @Local(argsOnly = true) MenuProvider provider) {
		if (provider instanceof IMenuProviderExtension extension && !extension.shouldTriggerClientSideContainerClosingOnOpen()) {
			player.doCloseContainer();
		} else {
			original.call(player);
		}
	}
}
