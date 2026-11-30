package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

@FunctionalInterface
public interface IPayloadHandler<T extends CustomPacketPayload> {
   void handle(T payload, IPayloadContext context);
}
