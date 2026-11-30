package net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common;

import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;

public class CommonPayloads {
	private static boolean registered = false;

	public static void registerPackets() {
		if (registered) {
			return;
		}

		registered = true;
		PayloadRegistrar.playToServer(SetGhostSlotPayload.TYPE, SetGhostSlotPayload.STREAM_CODEC, SetGhostSlotPayload::handlePayload);
		PayloadRegistrar.playToServer(SetMemorySlotPayload.TYPE, SetMemorySlotPayload.STREAM_CODEC, SetMemorySlotPayload::handlePayload);
	}
}
