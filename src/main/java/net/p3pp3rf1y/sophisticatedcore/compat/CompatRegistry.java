package net.p3pp3rf1y.sophisticatedcore.compat;

import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

public class CompatRegistry {
	private static final Map<CompatInfo, List<Supplier<Supplier<ICompat>>>> compatFactories = new ConcurrentHashMap<>();
	private static final Map<CompatInfo, List<ICompat>> loadedCompats = new ConcurrentHashMap<>();

	public static void registerCompat(CompatInfo info, Supplier<Supplier<ICompat>> factory) {
		compatFactories.computeIfAbsent(info, k -> new ArrayList<>()).add(factory);
	}

	private static boolean setupDone = false;

	/** Runs the setup of all loaded compats once (NeoForge FMLCommonSetupEvent: after all mods were initialized, before a world loads). */
	public static synchronized void setupCompatsOnce() {
		if (!setupDone) {
			setupDone = true;
			setupCompats();
		}
	}

	public static void setupCompats() {
		loadedCompats.values().forEach(compats -> compats.forEach(ICompat::setup));
	}

	public static void initCompats() {
		compatFactories.forEach((compatInfo, factories) -> {
			if (compatInfo.isLoaded()) {
				factories.forEach(factory -> {
					try {
						loadedCompats.computeIfAbsent(compatInfo, k -> new ArrayList<>()).add(factory.get().get());
					} catch (Exception e) {
						SophisticatedCore.LOGGER.error("Error instantiating compatibility ", e);
					}
				});
			}
		});
		loadedCompats.values().forEach(compats -> compats.forEach(compat -> compat.init()));
	}
}
