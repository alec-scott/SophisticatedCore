package net.p3pp3rf1y.sophisticatedcore.upgrades.magnet;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.item.ItemResource;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.Transaction;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.transaction.TransactionContext;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.init.ModFluids;
import net.p3pp3rf1y.sophisticatedcore.settings.memory.MemorySettingsCategory;
import net.p3pp3rf1y.sophisticatedcore.upgrades.*;
import net.p3pp3rf1y.sophisticatedcore.util.XpHelper;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class MagnetUpgradeWrapper extends UpgradeWrapperBase<MagnetUpgradeWrapper, MagnetUpgradeItem>
		implements
			IContentsFilteredUpgrade,
			ITickableUpgrade,
			IPickupResponseUpgrade {
	private static final String PREVENT_REMOTE_MOVEMENT = "PreventRemoteMovement";
	private static final String ALLOW_MACHINE_MOVEMENT = "AllowMachineRemoteMovement";
	private static final int COOLDOWN_TICKS = 10;

	private static long nextTickTime = Long.MIN_VALUE;

	public static void globalPostTick(ServerLevel level) {
		long gameTime = level.getGameTime();
		if (gameTime > nextTickTime) {
			nextTickTime = gameTime + COOLDOWN_TICKS;
		}
	}

	public static void onWorldUnload() {
		nextTickTime = Long.MIN_VALUE;
	}

	private static final int FULL_COOLDOWN_TICKS = 40;
	private final ContentsFilterLogic filterLogic;

	private static final Set<IMagnetPreventionChecker> magnetCheckers = new HashSet<>();

	public static void addMagnetPreventionChecker(IMagnetPreventionChecker checker) {
		magnetCheckers.add(checker);
	}

	public MagnetUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
		filterLogic = new ContentsFilterLogic(upgrade, upgradeSaveHandler, upgradeItem.getFilterSlotCount(), storageWrapper::getInventoryHandler,
				storageWrapper.getSettingsHandler().getTypeCategory(MemorySettingsCategory.class), ModCoreDataComponents.FILTER_ATTRIBUTES);
	}

	private boolean isInCooldown(Level level, @Nullable Entity entity) {
		if (!(entity instanceof Player)) {
			return super.isInCooldown(level);
		}

		return nextTickTime > level.getGameTime();
	}

	@Override
	public ContentsFilterLogic getFilterLogic() {
		return filterLogic;
	}

	@Override
	public int pickup(Level level, ItemResource resource, int amount, TransactionContext tx) {
		if (!shouldPickupItems() || !filterLogic.matchesFilter(resource)) {
			return 0;
		}

		return storageWrapper.getInventoryForUpgradeProcessing().insert(resource, amount, tx);
	}

	@Override
	public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
		if (isInCooldown(level, entity)) {
			return;
		}

		int cooldown = shouldPickupItems() ? pickupItems(entity, level, pos) : FULL_COOLDOWN_TICKS;

		if (shouldPickupXp() && canFillStorageWithXp()) {
			cooldown = Math.min(cooldown, pickupXpOrbs(entity, level, pos));
		}

		setCooldown(level, cooldown);
	}

	private boolean canFillStorageWithXp() {
		return storageWrapper.getFluidHandler().map(fluidHandler -> {
			try (Transaction tx = Transaction.openRoot()) {
				return fluidHandler.insert(ModFluids.EXPERIENCE_TAG, 1, ModFluids.XP_STILL.get(), tx) > 0;
			}
		}).orElse(false);
	}

	private int pickupXpOrbs(@Nullable Entity entity, Level level, BlockPos pos) {
		List<ExperienceOrb> xpEntities = level.getEntitiesOfClass(ExperienceOrb.class, new AABB(pos).inflate(upgradeItem.getRadius()), e -> true);
		if (xpEntities.isEmpty()) {
			return COOLDOWN_TICKS;
		}

		int cooldown = COOLDOWN_TICKS;
		for (ExperienceOrb xpOrb : xpEntities) {
			if (xpOrb.isAlive() && !canNotPickup(xpOrb, entity) && !tryToFillTank(xpOrb, entity, level)) {
				cooldown = FULL_COOLDOWN_TICKS;
				break;
			}
		}
		return cooldown;
	}

	private boolean tryToFillTank(ExperienceOrb xpOrb, @Nullable Entity entity, Level level) {
		int amountToTransfer = XpHelper.experienceToLiquid(xpOrb.getValue());

		return storageWrapper.getFluidHandler().map(fluidHandler -> {
			int amountAdded;
			try (Transaction tx = Transaction.openRoot()) {
				amountAdded = fluidHandler.insert(ModFluids.EXPERIENCE_TAG, amountToTransfer, ModFluids.XP_STILL.get(), tx);
				if (amountAdded > 0) {
					tx.commit();
				}
			}

			if (amountAdded > 0) {
				Vec3 pos = xpOrb.position();
				xpOrb.setValue(0);
				xpOrb.discard();

				Player player = entity instanceof Player ? (Player) entity : null;

				if (player != null) {
					playXpPickupSound(level, player);
				}

				if (amountToTransfer > amountAdded) {
					level.addFreshEntity(
							new ExperienceOrb(level, pos.x(), pos.y(), pos.z(), (int) XpHelper.liquidToExperience(amountToTransfer - amountAdded)));
				}
				return true;
			}
			return false;
		}).orElse(false);
	}

	private int pickupItems(@Nullable Entity entity, Level level, BlockPos pos) {
		List<ItemEntity> itemEntities = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(upgradeItem.getRadius()), e -> true);
		if (itemEntities.isEmpty()) {
			return COOLDOWN_TICKS;
		}

		Player player = entity instanceof Player ? (Player) entity : null;

		int cooldown = FULL_COOLDOWN_TICKS;
		for (ItemEntity itemEntity : itemEntities) {
			if (!itemEntity.isAlive() || itemEntity.pickupDelay == ItemEntity.INFINITE_PICKUP_DELAY || !filterLogic.matchesFilter(itemEntity.getItem())
					|| canNotPickup(itemEntity, entity)) {
				continue;
			}
			if (tryToInsertItem(player, itemEntity)) {
				if (player != null) {
					playItemPickupSound(level, player);
				}
				cooldown = COOLDOWN_TICKS;
			}
		}
		return cooldown;
	}

	@SuppressWarnings("squid:S1764")
	// this actually isn't a case of identical values being used as both side are random float value thus -1 to 1 as a result
	private static void playItemPickupSound(Level level, @Nonnull Player player) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
				(level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 1.4F + 2.0F);
	}

	@SuppressWarnings("squid:S1764")
	// this actually isn't a case of identical values being used as both side are random float value thus -1 to 1 as a result
	private static void playXpPickupSound(Level level, @Nonnull Player player) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.1F,
				(level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.35F + 0.9F);
	}

	private boolean isBlockedBySomething(Entity entity) {
		for (IMagnetPreventionChecker checker : magnetCheckers) {
			if (checker.isBlocked(entity)) {
				return true;
			}
		}
		return false;
	}

	private boolean canNotPickup(Entity pickedUpEntity, @Nullable Entity entity) {
		if (isBlockedBySomething(pickedUpEntity)) {
			return true;
		}

		// the flags count if they are set either as entity tags (the /tag command) or in NeoForge style persistent data provided by another mod's NeoForge layer
		boolean preventRemoteMovement = hasFlag(pickedUpEntity, PREVENT_REMOTE_MOVEMENT);
		return entity instanceof Player
				? preventRemoteMovement
				: preventRemoteMovement && !hasFlag(pickedUpEntity, ALLOW_MACHINE_MOVEMENT);
	}

	private static boolean hasFlag(Entity entity, String flag) {
		if (entity.entityTags().contains(flag)) {
			return true;
		}
		CompoundTag persistentData = getPersistentData(entity);
		return persistentData != null && persistentData.contains(flag);
	}

	@Nullable
	private static CompoundTag getPersistentData(Entity entity) {
		if (GET_PERSISTENT_DATA == null) {
			return null;
		}
		try {
			return (CompoundTag) GET_PERSISTENT_DATA.invoke(entity);
		} catch (Throwable e) {
			return null;
		}
	}

	private static final MethodHandle GET_PERSISTENT_DATA = findPersistentDataGetter();

	/** Entity#getPersistentData only exists when another mod (for example AE2: Fabricated) injects the NeoForge one, so it is looked up reflectively. */
	@Nullable
	private static MethodHandle findPersistentDataGetter() {
		try {
			Method method = Entity.class.getMethod("getPersistentData");
			if (method.getReturnType() != CompoundTag.class) {
				return null;
			}
			return MethodHandles.publicLookup().unreflect(method);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return null;
		}
	}

	private boolean tryToInsertItem(@Nullable Player player, ItemEntity itemEntity) {
		ItemStack stack = itemEntity.getItem();
		ItemStack originalStack = stack.copy();
		Item item = stack.getItem();
		ItemResource resource = ItemResource.of(stack);

		int pickedUpCount;
		try (Transaction tx = Transaction.openRoot()) {
			pickedUpCount = storageWrapper.getInventoryForUpgradeProcessing().insert(resource, stack.getCount(), tx);
			if (pickedUpCount == 0) {
				return false;
			}
			tx.commit();
		}
		itemEntity.setItem(resource.toStack(originalStack.getCount() - pickedUpCount));
		// the same calls vanilla ItemEntity#playerTouch makes after a pickup (take, discard when empty, stat, onItemPickup), NeoForge fires ItemEntityPickupEvent.Post after them
		if (player != null) {
			player.take(itemEntity, pickedUpCount);
		}
		if (itemEntity.getItem().isEmpty()) {
			itemEntity.discard();
		}
		if (player != null) {
			player.awardStat(Stats.ITEM_PICKED_UP.get(item), pickedUpCount);
			player.onItemPickup(itemEntity);
		}
		return true;
	}

	public void setPickupItems(boolean pickupItems) {
		upgrade.set(ModCoreDataComponents.PICKUP_ITEMS, pickupItems);
		save();
	}

	public boolean shouldPickupItems() {
		return supportsItemPickup() && upgrade.getOrDefault(ModCoreDataComponents.PICKUP_ITEMS, true);
	}

	public boolean supportsItemPickup() {
		return storageWrapper.supportsItemContents();
	}

	public void setPickupXp(boolean pickupXp) {
		upgrade.set(ModCoreDataComponents.PICKUP_XP, pickupXp);
		save();
	}

	public boolean shouldPickupXp() {
		return upgrade.getOrDefault(ModCoreDataComponents.PICKUP_XP, true);
	}
}
