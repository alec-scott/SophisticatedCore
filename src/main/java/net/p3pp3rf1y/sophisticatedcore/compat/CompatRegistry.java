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

	public static synchronized void setupCompats() {
		loadedCompats.values().forEach(compats -> compats.forEach(ICompat::setup));
	}

	private static final java.util.Set<Supplier<Supplier<ICompat>>> initializedFactories = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

	/**
	 * Instantiates and initializes the compats whose mod is loaded. Every mod that registers compats calls this from its own initializer after
	 * registering them; a compat that was already initialized is skipped, so Core's compats are not initialized twice.
	 */
	public static synchronized void initCompats() {
		List<ICompat> newCompats = new ArrayList<>();
		compatFactories.forEach((compatInfo, factories) -> {
			if (compatInfo.isLoaded()) {
				factories.forEach(factory -> {
					if (!initializedFactories.add(factory)) {
						return;
					}
					try {
						ICompat compat = factory.get().get();
						loadedCompats.computeIfAbsent(compatInfo, k -> new ArrayList<>()).add(compat);
						newCompats.add(compat);
					} catch (Exception e) {
						SophisticatedCore.LOGGER.error("Error instantiating compatibility ", e);
					}
				});
			}
		});
		newCompats.forEach(ICompat::init);
	}
}
