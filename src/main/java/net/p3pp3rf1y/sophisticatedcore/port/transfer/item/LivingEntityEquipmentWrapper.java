package net.p3pp3rf1y.sophisticatedcore.port.transfer.item;

import com.google.common.collect.MapMaker;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.CombinedResourceHandler;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.ResourceHandler;

/**
 * Exposes the armor or hands equipment of a LivingEntity as a ResourceHandler using LivingEntity#getItemBySlot and LivingEntity#setItemSlot.
 * Mirrors NeoForge's LivingEntityEquipmentWrapper. Vanilla setItemSlot already calls onEquipItem, so no delayed action is needed on commit.
 */
public class LivingEntityEquipmentWrapper {
	private static final Map<LivingEntity, LivingEntityEquipmentWrapper> WRAPPERS = new MapMaker().weakKeys().weakValues().makeMap();

	/** Gets a wrapper for all equipment slots of the given type. Players are not supported here, use PlayerInventoryWrapper. */
	public static ResourceHandler<ItemResource> of(LivingEntity entity, EquipmentSlot.Type equipmentType) {
		if (entity instanceof Player player) {
			return switch (equipmentType) {
				case HAND -> PlayerInventoryWrapper.of(player).getHandSlots();
				case HUMANOID_ARMOR -> PlayerInventoryWrapper.of(player).getArmorSlots();
				default -> throw new IllegalArgumentException("Wrapping the equipment type " + equipmentType + " of a player is not supported.");
			};
		}
		return WRAPPERS.computeIfAbsent(entity, LivingEntityEquipmentWrapper::new).byType.get(equipmentType);
	}

	private final LivingEntity entity;
	private final Map<EquipmentSlot.Type, EquipmentTypeWrapper> byType = new EnumMap<>(EquipmentSlot.Type.class);

	private LivingEntityEquipmentWrapper(LivingEntity entity) {
		this.entity = entity;
		for (EquipmentSlot.Type equipmentType : EquipmentSlot.Type.values()) {
			ArrayList<SlotWrapper> slotWrappers = new ArrayList<>();
			for (EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
				if (equipmentSlot.getType() == equipmentType) {
					slotWrappers.add(new SlotWrapper(equipmentSlot));
				}
			}
			byType.put(equipmentType, new EquipmentTypeWrapper(slotWrappers.toArray(SlotWrapper[]::new)));
		}
	}

	private static class EquipmentTypeWrapper extends CombinedResourceHandler<ItemResource> {
		EquipmentTypeWrapper(SlotWrapper... handlers) {
			super(handlers);
		}
	}

	private class SlotWrapper extends ItemStackResourceHandler {
		private final EquipmentSlot slot;

		private SlotWrapper(EquipmentSlot slot) {
			this.slot = slot;
		}

		@Override
		protected ItemStack getStack() {
			return entity.getItemBySlot(slot);
		}

		@Override
		protected void setStack(ItemStack stack) {
			entity.setItemSlot(slot, stack);
		}

		@Override
		protected boolean isValid(ItemResource resource) {
			return entity.isEquippableInSlot(resource.toStack(), slot);
		}

		@Override
		protected int getCapacity(ItemResource resource) {
			int slotLimit = slot.countLimit == 0 ? Item.ABSOLUTE_MAX_STACK_SIZE : slot.countLimit;
			return resource.isEmpty() ? slotLimit : Math.min(slotLimit, resource.getMaxStackSize());
		}

		@Override
		public String toString() {
			return "entity equipment wrapper[entity=" + entity + ",slot=" + slot + "]";
		}
	}
}
