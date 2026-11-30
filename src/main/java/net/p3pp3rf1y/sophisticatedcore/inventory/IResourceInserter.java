package net.p3pp3rf1y.sophisticatedcore.inventory;

import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;

public interface IResourceInserter {
	int insert(int index, ItemResource resource, int amount, TransactionContext transaction);
}
