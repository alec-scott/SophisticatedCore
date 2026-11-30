package net.p3pp3rf1y.sophisticatedcore;

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.fml.config.ModConfig;
import net.p3pp3rf1y.sophisticatedcore.common.CommonEventHandler;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry;
import net.p3pp3rf1y.sophisticatedcore.init.ModCompat;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.inventory.StorageWrapperRepository;
import net.p3pp3rf1y.sophisticatedcore.port.server.DeferredServerTasks;
import net.p3pp3rf1y.sophisticatedcore.port.server.ServerLifecycleHooks;
import net.p3pp3rf1y.sophisticatedcore.settings.DatapackSettingsTemplateManager;
import net.p3pp3rf1y.sophisticatedcore.util.RecipeHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Common entrypoint (the NeoForge @Mod constructor and its mod bus / game bus listeners). */
public class SophisticatedCore implements ModInitializer {
	public static final String MOD_ID = "sophisticatedcore";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
	private static String networkProtocolVersion;
	public final CommonEventHandler commonEventHandler = new CommonEventHandler();

	@Override
	public void onInitialize() {
		networkProtocolVersion = FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
		ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.COMMON, Config.COMMON_SPEC);
		ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
		// the config screen is registered by SophisticatedCoreClient
		DeferredServerTasks.register();
		commonEventHandler.registerHandlers();
		ModCompat.register();
		Config.COMMON.initListeners();
		ModCoreDataComponents.register();
		ModItems.register();

		// FMLConstructModEvent (enqueued work) and FMLCommonSetupEvent
		CompatRegistry.initCompats();
		// setupCompats runs once all mods are initialized, see SERVER_STARTING below and SophisticatedCoreClient

		ServerLevelEvents.LOAD.register((server, level) -> {
			// the level can load before SERVER_STARTING: the server cache is picked by the level side (RecipeHelper#setLevel)
			ServerLifecycleHooks.setCurrentServer(server);
			levelLoaded(level);
		});
		ServerLifecycleEvents.SERVER_STARTING.register(ServerLifecycleHooks::setCurrentServer);
		ServerLifecycleEvents.SERVER_STARTING.register(server -> CompatRegistry.setupCompatsOnce());
		ServerLifecycleEvents.SERVER_STARTED.register(SophisticatedCore::serverStarted);
		ServerLifecycleEvents.SERVER_STOPPED.register(SophisticatedCore::serverStopped);
		onResourceReload();
	}

	/** Also called for the client level by SophisticatedCoreClient. */
	public static void levelLoaded(Level level) {
		if (level.isClientSide() || level.dimension().equals(Level.OVERWORLD)) {
			RecipeHelper.setLevel(level);
		}
	}

	private static void serverStarted(net.minecraft.server.MinecraftServer server) {
		ServerLevel world = server.getLevel(Level.OVERWORLD);
		if (world != null) {
			StorageWrapperRepository.clearCache();
			Config.COMMON.saveIfChanged();
		}
	}

	private static void serverStopped(net.minecraft.server.MinecraftServer server) {
		StorageWrapperRepository.clearCache();
		RecipeHelper.clearListeners();
		ServerLifecycleHooks.setCurrentServer(null);
	}

	private static void onResourceReload() {
		ResourceLoader.get(net.minecraft.server.packs.PackType.SERVER_DATA).registerReloadListener(DatapackSettingsTemplateManager.Loader.KEY,
				DatapackSettingsTemplateManager.Loader.INSTANCE);
	}

	public static Identifier getIdentifier(String regName) {
		return Identifier.parse(getRegistryName(regName));
	}

	public static String getRegistryName(String regName) {
		return MOD_ID + ":" + regName;
	}

	public static String getNetworkProtocolVersion() {
		return networkProtocolVersion;
	}
}
