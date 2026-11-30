package net.p3pp3rf1y.sophisticatedcore;

import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.p3pp3rf1y.sophisticatedcore.client.ClientEventHandler;
import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;

/** Client entrypoint (the client part of the NeoForge @Mod constructor). */
public class SophisticatedCoreClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (!FabricLoader.getInstance().isModLoaded("configured")) {
			ConfigScreenFactoryRegistry.INSTANCE.register(SophisticatedCore.MOD_ID, ConfigurationScreen::new);
		}
		ClientEventHandler.registerHandlers();
		PayloadRegistrar.installClientReceivers();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(client -> net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry.setupCompatsOnce());
	}
}
