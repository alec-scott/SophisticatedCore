package net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction;

/** A journal with no state of its own that just runs a callback once the root transaction commits. */
public final class RootCommitJournal extends SnapshotJournal<Object> {
   private static final Object NONE = new Object();
   private final Runnable rootCommitCallback;

   public RootCommitJournal(Runnable rootCommitCallback) {
      this.rootCommitCallback = rootCommitCallback;
   }

   @Override
   protected Object createSnapshot() {
      return NONE;
   }

   @Override
   protected void revertToSnapshot(Object snapshot) {
   }

   @Override
   protected void onRootCommit(Object originalState) {
      this.rootCommitCallback.run();
   }
}
