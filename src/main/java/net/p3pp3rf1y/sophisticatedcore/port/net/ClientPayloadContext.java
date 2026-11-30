package net.p3pp3rf1y.sophisticatedcore.port.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;

/** Client side context. Only load this class on the client. */
public record ClientPayloadContext(ClientPlayNetworking.Context context) implements IPayloadContext {
   @Override
   public PacketFlow flow() {
      return PacketFlow.CLIENTBOUND;
   }

   @Override
   public Player player() {
      return this.context.player();
   }

   @Override
   public IPayloadContext.Connection connection() {
      return reason -> this.context.client().getConnection().getConnection().disconnect(reason);
   }
}
