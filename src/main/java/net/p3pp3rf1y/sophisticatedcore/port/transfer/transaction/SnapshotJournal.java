package net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction;

import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import org.jetbrains.annotations.Nullable;

/** NeoForge-style snapshot journal, backed by Fabric's {@link SnapshotParticipant}. */
public abstract class SnapshotJournal<T> {
   private final Participant participant = new Participant();
   private int snapshotCount = 0;
   @Nullable
   private T originalState = null;
   private boolean hasOriginal = false;

   protected abstract T createSnapshot();

   protected abstract void revertToSnapshot(T snapshot);

   protected void releaseSnapshot(T snapshot) {
   }

   protected void onRootCommit(T originalState) {
   }

   public final boolean isInTransaction() {
      return this.snapshotCount > 0;
   }

   public void updateSnapshots(TransactionContext transaction) {
      this.participant.updateSnapshots(transaction.fabric());
   }

   private final class Participant extends SnapshotParticipant<T> {
      @Override
      protected T createSnapshot() {
         SnapshotJournal.this.snapshotCount++;
         T snapshot = SnapshotJournal.this.createSnapshot();
         if (!SnapshotJournal.this.hasOriginal) {
            SnapshotJournal.this.hasOriginal = true;
            SnapshotJournal.this.originalState = snapshot;
         }

         return snapshot;
      }

      @Override
      protected void readSnapshot(T snapshot) {
         SnapshotJournal.this.revertToSnapshot(snapshot);
         if (SnapshotJournal.this.hasOriginal && SnapshotJournal.this.originalState == snapshot) {
            SnapshotJournal.this.hasOriginal = false;
            SnapshotJournal.this.originalState = null;
         }
      }

      @Override
      protected void releaseSnapshot(T snapshot) {
         if (SnapshotJournal.this.snapshotCount > 0) {
            SnapshotJournal.this.snapshotCount--;
         }

         SnapshotJournal.this.releaseSnapshot(snapshot);
      }

      @Override
      protected void onFinalCommit() {
         T original = SnapshotJournal.this.originalState;
         boolean had = SnapshotJournal.this.hasOriginal;
         SnapshotJournal.this.originalState = null;
         SnapshotJournal.this.hasOriginal = false;
         SnapshotJournal.this.snapshotCount = 0;
         if (had) {
            SnapshotJournal.this.onRootCommit(original);
         }
      }
   }
}
