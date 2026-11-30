package net.p3pp3rf1y.sophisticatedcore.port.net;

import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;

/** Small stand-in for NeoForge IPayloadContext on top of the Fabric networking contexts. */
public interface IPayloadContext {
   PacketFlow flow();

   Player player();

   /** Fabric already delivers packets on the game thread, so the work runs immediately. */
   default CompletableFuture<Void> enqueueWork(Runnable work) {
      CompletableFuture<Void> future = new CompletableFuture<>();

      try {
         work.run();
         future.complete(null);
      } catch (Throwable throwable) {
         future.completeExceptionally(throwable);
      }

      return future;
   }

   Connection connection();

   interface Connection {
      void disconnect(Component reason);
   }
}
