package net.p3pp3rf1y.sophisticatedcore.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.p3pp3rf1y.sophisticatedcore.controller.ControllerBlockEntityBase;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.event.PortEvents;
import net.p3pp3rf1y.sophisticatedcore.port.server.DeferredServerTasks;
import net.p3pp3rf1y.sophisticatedcore.crafting.EnderLinkerClearRecipe;
import net.p3pp3rf1y.sophisticatedcore.crafting.EnderLinkerEndpointRecipe;
import net.p3pp3rf1y.sophisticatedcore.init.ModFluids;
import net.p3pp3rf1y.sophisticatedcore.init.ModParticles;
import net.p3pp3rf1y.sophisticatedcore.init.ModPayloads;
import net.p3pp3rf1y.sophisticatedcore.init.ModRecipes;
import net.p3pp3rf1y.sophisticatedcore.inventory.ItemStackKey;
import net.p3pp3rf1y.sophisticatedcore.upgrades.blockconverter.RecentCraftedResultStorage;
import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.ServerStorageSoundHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.magnet.MagnetUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedcore.util.CoreFakePlayer;
import net.p3pp3rf1y.sophisticatedcore.util.RecipeHelper;

public class CommonEventHandler {
	public void registerHandlers() {
		ModFluids.register();
		ModParticles.registerParticles();
		ModRecipes.register();
		ModPayloads.registerPayloads();

		ServerTickEvents.END_SERVER_TICK.register(CommonEventHandler::onTickEnd);
		ServerTickEvents.END_SERVER_TICK.register(server -> net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction.runQueuedAfterRootClose());
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> RecipeHelper.onDataPackSync());
		ServerLifecycleEvents.SERVER_STARTED.register(RecipeHelper::markRecipesForSync);
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> RecipeHelper.markRecipesForSync(server));
		ServerLevelEvents.UNLOAD.register((server, level) -> ServerStorageSoundHandler.onWorldUnload(level));
		ServerTickEvents.END_LEVEL_TICK.register(ServerStorageSoundHandler::tick);
		ServerTickEvents.START_LEVEL_TICK.register(MagnetUpgradeWrapper::globalPostTick);
		ServerLevelEvents.UNLOAD.register((server, level) -> MagnetUpgradeWrapper.onWorldUnload());
		ServerLevelEvents.UNLOAD.register((server, level) -> CoreFakePlayer.onDimensionUnload(level));
		net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer.register(net.p3pp3rf1y.sophisticatedcore.port.crafting.CustomDisplayIngredient.SERIALIZER);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onPlayerLoggedIn(handler.getPlayer()));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> onPlayerLoggedOut(handler.getPlayer()));
		PortEvents.ITEM_CRAFTED.register(CommonEventHandler::onEnderLinkCrafted);
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !(stack.getItem() instanceof net.p3pp3rf1y.sophisticatedcore.linkedstorage.EnderLinkerItem linker)) {
				return net.minecraft.world.InteractionResult.PASS;
			}
			return linker.onItemUseFirst(stack, new net.minecraft.world.item.context.UseOnContext(player, hand, hitResult));
		});
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof ControllerBlockEntityBase controller) {
				// the chunk is still loading here, the controller asks for other chunks
				DeferredServerTasks.defer(() -> {
					if (!controller.isRemoved()) {
						controller.onLoad();
					}
				});
			}
		});
		// NeoForge BlockEntity#onChunkUnloaded: BLOCK_ENTITY_UNLOAD also fires when a block entity is removed, the chunk unload event is the equivalent
		ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> chunk.getBlockEntities().values().forEach(blockEntity -> {
			if (blockEntity instanceof ControllerBlockEntityBase controller) {
				controller.onChunkUnloaded();
			}
		}));
	}

	private static void onPlayerLoggedIn(ServerPlayer serverPlayer) {
		RecentCraftedResultStorage.syncToPlayer(serverPlayer);
	}

	private static void onPlayerLoggedOut(ServerPlayer player) {
		EnderLinkerEndpointRecipe.clearInFlightClaim(player.getUUID());
	}

	private static void onEnderLinkCrafted(Player player, ItemStack crafting, Container craftMatrix) {
		if (player.level() instanceof ServerLevel level) {
			EnderLinkerClearRecipe.clearPendingCraftClaim(level, craftMatrix);
			EnderLinkerEndpointRecipe.issueCraftClaim(player, crafting);
			if (EnderLinkerEndpointRecipe.completeCraft(level, player, craftMatrix, crafting)) {
				EnderLinkerEndpointRecipe.finalizeDeliveredCraftResult(level, crafting, player.getInventory(),
						player.containerMenu.getCarried());
			}
		}
	}

	public static void onTickEnd(MinecraftServer server) {
		ItemStackKey.clearCache();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			EnderLinkerEndpointRecipe.finalizePendingCraftResult(player.level(), player.containerMenu.getCarried());
		}
		EnderLinkerEndpointRecipe.clearInFlightClaims();
	}
}
