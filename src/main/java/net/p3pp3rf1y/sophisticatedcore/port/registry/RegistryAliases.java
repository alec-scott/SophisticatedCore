package net.p3pp3rf1y.sophisticatedcore.port.registry;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** Registry name aliases (NeoForge Registry#addAlias). Applied to registry lookups by MixinMappedRegistry. */
public final class RegistryAliases {
	private static final Map<Identifier, Map<Identifier, Identifier>> ALIASES = new HashMap<>();

	private RegistryAliases() {
	}

	public static void add(ResourceKey<?> registryKey, Identifier from, Identifier to) {
		ALIASES.computeIfAbsent(registryKey.identifier(), k -> new HashMap<>()).put(from, to);
	}

	/** Returns the aliased target of the name, or the name itself. */
	public static Identifier resolve(ResourceKey<?> registryKey, Identifier name) {
		Map<Identifier, Identifier> map = ALIASES.get(registryKey.identifier());
		if (map == null) {
			return name;
		}
		Identifier target = map.get(name);
		return target == null ? name : target;
	}

	public static boolean hasAliases(ResourceKey<?> registryKey) {
		return ALIASES.containsKey(registryKey.identifier());
	}
}
