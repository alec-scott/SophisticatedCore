package net.p3pp3rf1y.sophisticatedcore.port.server;

import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/** Stand-in for NeoForge ServerLifecycleHooks: the server reference is kept from Fabric's server lifecycle events. */
public final class ServerLifecycleHooks {
	@Nullable
	private static volatile MinecraftServer currentServer;

	private ServerLifecycleHooks() {
	}

	@Nullable
	public static MinecraftServer getCurrentServer() {
		return currentServer;
	}

	public static void setCurrentServer(@Nullable MinecraftServer server) {
		currentServer = server;
	}

	/** Replacement for {@code Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER}. */
	public static boolean isServerThread() {
		MinecraftServer server = currentServer;
		return server != null && server.isSameThread();
	}
}
