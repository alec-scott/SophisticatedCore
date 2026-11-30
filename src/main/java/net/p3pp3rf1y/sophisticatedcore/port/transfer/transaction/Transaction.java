package net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction;

import org.jetbrains.annotations.Nullable;

/** NeoForge-style transaction handle implemented on top of a Fabric Transfer API transaction. */
public final class Transaction implements AutoCloseable, TransactionContext {
   private final net.fabricmc.fabric.api.transfer.v1.transaction.Transaction inner;
   private boolean open = true;

   private Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction inner) {
      this.inner = inner;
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
      }
   }

   @Override
   public void close() {
      if (this.open) {
         this.open = false;
         this.inner.close();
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
