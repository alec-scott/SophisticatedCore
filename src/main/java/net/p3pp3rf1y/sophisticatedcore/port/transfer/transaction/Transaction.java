package net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction;

import org.jetbrains.annotations.Nullable;

/** NeoForge-style transaction handle implemented on top of a Fabric Transfer API transaction. */
public final class Transaction implements AutoCloseable, TransactionContext {
   private final net.fabricmc.fabric.api.transfer.v1.transaction.Transaction inner;
   private boolean open = true;

   private Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction inner) {
      this.inner = inner;
   }

   private static final ThreadLocal<java.util.ArrayDeque<Runnable>> AFTER_ROOT_CLOSE = ThreadLocal.withInitial(java.util.ArrayDeque::new);

   /**
    * Runs the action once no transaction is open on this thread. NeoForge lets root commit callbacks open a new root transaction; Fabric forbids
    * opening one while the outer transaction is still closing (its final commit callbacks run then), so such actions wait until it has closed.
    * Queued actions run when a transaction of this layer closes, or at the end of the server / client tick for transactions opened elsewhere.
    */
   public static void runAfterRootClose(Runnable action) {
      if (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getLifecycle() == net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.Lifecycle.NONE) {
         action.run();
      } else {
         AFTER_ROOT_CLOSE.get().add(action);
      }
   }

   /** Runs the queued actions of runAfterRootClose if no transaction is open on this thread. */
   public static void runQueuedAfterRootClose() {
      java.util.ArrayDeque<Runnable> queue = AFTER_ROOT_CLOSE.get();
      while (!queue.isEmpty() && net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getLifecycle() == net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.Lifecycle.NONE) {
         queue.poll().run();
      }
   }

   public static Transaction openRoot() {
      return new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter());
   }

   public static Transaction open(@Nullable TransactionContext parent) {
      if (parent == null) {
         return openRoot();
      }

      return new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openNested(parent.fabric()));
   }

   public void commit() {
      if (this.open) {
         this.open = false;
         this.inner.commit();
         runQueuedAfterRootClose();
      }
   }

   @Override
   public void close() {
      if (this.open) {
         this.open = false;
         this.inner.close();
         runQueuedAfterRootClose();
      }
   }

   @Override
   public int depth() {
      return this.inner.nestingDepth();
   }

   @Override
   public net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric() {
      return this.inner;
   }

   @Override
   public String toString() {
      return "Transaction[depth=" + this.depth() + ", open=" + this.open + "]";
   }
}
