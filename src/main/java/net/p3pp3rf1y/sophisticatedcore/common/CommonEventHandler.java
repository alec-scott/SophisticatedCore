package net.p3pp3rf1y.sophisticatedcore.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> RecipeHelper.onDataPackSync());
		ServerLifecycleEvents.SERVER_STARTED.register(RecipeHelper::markRecipesForSync);
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> RecipeHelper.markRecipesForSync(server));
		ServerLevelEvents.UNLOAD.register((server, level) -> ServerStorageSoundHandler.onWorldUnload(level));
		ServerTickEvents.END_LEVEL_TICK.register(ServerStorageSoundHandler::tick);
		ServerTickEvents.START_LEVEL_TICK.register(MagnetUpgradeWrapper::globalPostTick);
		ServerLevelEvents.UNLOAD.register((server, level) -> MagnetUpgradeWrapper.onWorldUnload());
		ServerLevelEvents.UNLOAD.register((server, level) -> CoreFakePlayer.onDimensionUnload(level));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onPlayerLoggedIn(handler.getPlayer()));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> onPlayerLoggedOut(handler.getPlayer()));
		PortEvents.ITEM_CRAFTED.register(CommonEventHandler::onEnderLinkCrafted);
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
