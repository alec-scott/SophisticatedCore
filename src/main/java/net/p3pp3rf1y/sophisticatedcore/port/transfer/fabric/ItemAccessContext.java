package net.p3pp3rf1y.sophisticatedcore.port.transfer.fabric;

import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;

/** A Fabric ContainerItemContext over an ItemAccess, so that Fabric item lookups (buckets, tanks of other mods) can be used with it. */
public final class ItemAccessContext implements ContainerItemContext {
	private final ItemAccess access;
	private final SingleSlotStorage<ItemVariant> mainSlot = new SingleSlotStorage<>() {
		@Override
		public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
			if (resource.isBlank() || maxAmount <= 0) {
				return 0;
			}
			return ItemAccessContext.this.access.insert(FabricConversions.toResource(resource), FabricConversions.saturate(maxAmount),
					net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction));
		}

		@Override
		public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
			if (resource.isBlank() || maxAmount <= 0) {
				return 0;
			}
			return ItemAccessContext.this.access.extract(FabricConversions.toResource(resource), FabricConversions.saturate(maxAmount),
					net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext.wrap(transaction));
		}

		@Override
		public boolean isResourceBlank() {
			return ItemAccessContext.this.access.getResource().isEmpty();
		}

		@Override
		public ItemVariant getResource() {
			return FabricConversions.toVariant(ItemAccessContext.this.access.getResource());
		}

		@Override
		public long getAmount() {
			return ItemAccessContext.this.access.getAmount();
		}

		@Override
		public long getCapacity() {
			return ItemAccessContext.this.access.getResource().isEmpty() ? 0 : ItemAccessContext.this.access.getResource().getItem().getDefaultMaxStackSize();
		}
	};

	private ItemAccessContext(ItemAccess access) {
		this.access = access;
	}

	public static ContainerItemContext of(ItemAccess access) {
		return access instanceof ContextItemAccess contextAccess ? contextAccess.context() : new ItemAccessContext(access);
	}

	@Override
	public SingleSlotStorage<ItemVariant> getMainSlot() {
		return this.mainSlot;
	}

	@Override
	public long insertOverflow(ItemVariant itemVariant, long maxAmount, TransactionContext transactionContext) {
		return this.mainSlot.insert(itemVariant, maxAmount, transactionContext);
	}

	@Override
	public List<SingleSlotStorage<ItemVariant>> getAdditionalSlots() {
		return List.of();
	}
}
