package net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction;

/**
 * A transaction handle, mirroring NeoForge's {@code TransactionContext}. Backed by a Fabric transaction so that
 * handlers can be shared with Fabric Transfer API storages.
 */
public interface TransactionContext {
   int depth();

   /** The underlying Fabric transaction. */
   net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric();

   /** Wraps a Fabric context handed to us by a foreign storage. The wrapper can only be passed down, never closed. */
   static TransactionContext wrap(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric) {
      return new Foreign(fabric);
   }

   record Foreign(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric) implements TransactionContext {
      @Override
      public int depth() {
         return this.fabric.nestingDepth();
      }
   }
}
