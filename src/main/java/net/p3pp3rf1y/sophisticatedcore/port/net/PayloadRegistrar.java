package net.p3pp3rf1y.sophisticatedcore.port.net;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Stand-in for NeoForge PayloadRegistrar. Payload types are registered at once; clientbound receivers can only be
 * registered on the client, so they are queued and installed by {@link #installClientReceivers()} from the client entrypoint.
 */
public final class PayloadRegistrar {
	private static final List<Runnable> CLIENT_RECEIVERS = new ArrayList<>();

	private PayloadRegistrar() {
	}

	public static <T extends CustomPacketPayload> void playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
			IPayloadHandler<T> handler) {
		PayloadTypeRegistry.serverboundPlay().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle(payload, new ServerPayloadContext(context)));
	}

	public static <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
			IPayloadHandler<T> handler) {
		PayloadTypeRegistry.clientboundPlay().register(type, codec);
		CLIENT_RECEIVERS.add(() -> ClientPayloads.register(type, handler));
	}

	/** Call from the client entrypoint, after the common entrypoint registered the payloads. */
	public static void installClientReceivers() {
		CLIENT_RECEIVERS.forEach(Runnable::run);
		CLIENT_RECEIVERS.clear();
	}
}
