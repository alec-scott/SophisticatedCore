package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server sending, with the NeoForge call shape. Only call from the client. */
public final class ClientPacketDistributor {
   private ClientPacketDistributor() {
   }

   public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... more) {
      ClientPlayNetworking.send(payload);

      for (CustomPacketPayload extra : more) {
         ClientPlayNetworking.send(extra);
      }
   }
}
