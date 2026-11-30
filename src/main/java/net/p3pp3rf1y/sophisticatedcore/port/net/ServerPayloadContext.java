package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;

public record ServerPayloadContext(ServerPlayNetworking.Context context) implements IPayloadContext {
   @Override
   public PacketFlow flow() {
      return PacketFlow.SERVERBOUND;
   }

   @Override
   public Player player() {
      return this.context.player();
   }

   @Override
   public IPayloadContext.Connection connection() {
      return reason -> this.context.player().connection.disconnect(reason);
   }
}
