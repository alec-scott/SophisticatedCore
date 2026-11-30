package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client only. */
final class ClientPayloads {
	private ClientPayloads() {
	}

	static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler) {
		ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle(payload, new ClientPayloadContext(context)));
	}
}
