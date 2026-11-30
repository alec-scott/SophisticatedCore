package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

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

   public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z, double radius,
         CustomPacketPayload payload, CustomPacketPayload... more) {
      double radiusSqr = radius * radius;
      for (ServerPlayer player : level.players()) {
         if (player == excluded) {
            continue;
         }

         double dx = x - player.getX();
         double dy = y - player.getY();
         double dz = z - player.getZ();
         if (dx * dx + dy * dy + dz * dz < radiusSqr) {
            sendToPlayer(player, payload, more);
         }
      }
   }
}
