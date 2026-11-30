package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Server to client sending, with the NeoForge call shape. */
public final class PacketDistributor {
   private PacketDistributor() {
   }

   public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... more) {
      ServerPlayNetworking.send(player, payload);

      for (CustomPacketPayload extra : more) {
         ServerPlayNetworking.send(player, extra);
      }
   }
}
