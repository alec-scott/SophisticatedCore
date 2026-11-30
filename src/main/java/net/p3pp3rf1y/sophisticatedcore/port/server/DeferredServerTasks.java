package net.p3pp3rf1y.sophisticatedcore.port.server;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Runs tasks at the end of the current server tick. NeoForge calls BlockEntity#onLoad once the chunk is in the level, Fabric's block entity load event fires
 * while the chunk is still being loaded, where block entity code must not ask for other (or the same) chunks: the server thread would wait for the
 * chunk that it is loading. Such code runs from here instead.
 */
public final class DeferredServerTasks {
	private static final Queue<Runnable> TASKS = new ConcurrentLinkedQueue<>();

	private DeferredServerTasks() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> runAll());
	}

	public static void defer(Runnable task) {
		TASKS.add(task);
	}

	private static void runAll() {
		Runnable task;
		while ((task = TASKS.poll()) != null) {
			task.run();
		}
	}
}
