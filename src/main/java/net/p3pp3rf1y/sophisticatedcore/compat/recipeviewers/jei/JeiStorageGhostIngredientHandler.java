package net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.port.capabilities.Capabilities;
import net.p3pp3rf1y.sophisticatedcore.port.net.ClientPacketDistributor;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.port.fluids.FluidType;
import net.p3pp3rf1y.sophisticatedcore.port.transfer.access.ItemAccess;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.common.gui.IFilterSlot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.SetGhostSlotPayload;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogicContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeTab;
import net.p3pp3rf1y.sophisticatedcore.upgrades.voiding.VoidUpgradeTab;
import net.p3pp3rf1y.sophisticatedcore.util.CapabilityHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class JeiStorageGhostIngredientHandler<S extends StorageScreenBase<?>> implements IGhostIngredientHandler<S> {
	@Override
	public <I> List<Target<I>> getTargetsTyped(S gui, ITypedIngredient<I> ingredient, boolean doStart) {
		List<Target<I>> targets = new ArrayList<>();
		if (ingredient.getType() == VanillaTypes.ITEM_STACK) {
			StorageContainerMenuBase<?> container = gui.getMenu();
			ingredient.getItemStack().ifPresent(ghostStack -> {
				FluidStack fluidStack = CapabilityHelper.getFromCapability(ItemAccess.forStack(ghostStack), Capabilities.Fluid.ITEM,
						fluidHandler -> fluidHandler.size() > 0 ? fluidHandler.getResource(0).toStack(FluidType.BUCKET_VOLUME) : FluidStack.EMPTY,
						FluidStack.EMPTY);
				if (!fluidStack.isEmpty()) {
					gui.getUpgradeSettingsControl().getOpenTab().filter(tab -> tab instanceof PumpUpgradeTab.Advanced).map(PumpUpgradeTab.Advanced.class::cast)
							.ifPresent(pumpUpgradeTab -> addFluidTargets(pumpUpgradeTab, fluidStack, targets));
				}
				container.getOpenContainer().ifPresent(c -> c.getSlots().forEach(s -> {
					if (s instanceof IFilterSlot && s.mayPlace(ghostStack)) {
						targets.add(new Target<>() {
							@Override
							public Rect2i getArea() {
								return new Rect2i(gui.leftPos + s.x, gui.topPos + s.y, 17, 17);
							}

							@Override
							public void accept(I i) {
								ClientPacketDistributor.sendToServer(new SetGhostSlotPayload(ghostStack, s.index));
							}
						});
					}
				}));
			});
		} else if (ingredient.getType() == FabricTypes.FLUID_STACK) {
			gui.getUpgradeSettingsControl().getOpenTab().filter(tab -> tab instanceof PumpUpgradeTab.Advanced).map(PumpUpgradeTab.Advanced.class::cast)
					.ifPresent(pumpUpgradeTab -> FabricTypes.FLUID_STACK.castIngredient(ingredient.getIngredient())
							.map(JeiStorageGhostIngredientHandler::toFluidStack).ifPresent(ghostFluid -> addFluidTargets(pumpUpgradeTab, ghostFluid, targets)));
			gui.getUpgradeSettingsControl().getOpenTab().filter(tab -> tab instanceof VoidUpgradeTab).map(VoidUpgradeTab.class::cast)
					.ifPresent(voidUpgradeTab -> FabricTypes.FLUID_STACK.castIngredient(ingredient.getIngredient())
							.map(JeiStorageGhostIngredientHandler::toFluidStack).ifPresent(ghostFluid -> addVoidFluidTargets(gui, voidUpgradeTab, ghostFluid, targets)));
		}
		return targets;
	}

	// JEI Fabric fluid ingredients are Fabric variants with an amount in droplets (81 per mB)
	private static FluidStack toFluidStack(IJeiFluidIngredient ingredient) {
		return new FluidStack(ingredient.getFluidVariant().getFluid(), (int) Math.max(1, ingredient.getAmount() / 81), ingredient.getFluidVariant().getComponentsPatch());
	}

	private <I> void addFluidTargets(PumpUpgradeTab.Advanced pumpUpgradeTab, FluidStack ghostFluid, List<Target<I>> targets) {
		List<Position> slotTopLeftPositions = pumpUpgradeTab.getFluidFilterControl().getSlotTopLeftPositions();
		AtomicInteger slot = new AtomicInteger();
		for (slot.set(0); slot.get() < slotTopLeftPositions.size(); slot.incrementAndGet()) {
			Position position = slotTopLeftPositions.get(slot.get());
			targets.add(new Target<>() {
				private final int slotIndex = slot.get();
				@Override
				public Rect2i getArea() {
					return new Rect2i(position.x(), position.y(), 17, 17);
				}

				@Override
				public void accept(I i) {
					pumpUpgradeTab.getFluidFilterControl().setFluid(slotIndex, ghostFluid);
				}
			});
		}
	}

	private <I> void addVoidFluidTargets(S gui, VoidUpgradeTab voidUpgradeTab, FluidStack ghostFluid, List<Target<I>> targets) {
		gui.getMenu().getOpenContainer().ifPresent(container -> container.getSlots().forEach(slot -> {
			if (slot instanceof FilterLogicContainer.FilterLogicSlot filterSlot) {
				int filterSlotIndex = filterSlot.slot;
				targets.add(new Target<>() {
					@Override
					public Rect2i getArea() {
						return new Rect2i(gui.leftPos + slot.x, gui.topPos + slot.y, 17, 17);
					}

					@Override
					public void accept(I i) {
						voidUpgradeTab.setFluidFilter(filterSlotIndex, ghostFluid);
					}
				});
			}
		}));
	}

	@Override
	public void onComplete() {
		// noop
	}

	@Override
	public <I> boolean quickMove(S gui, ITypedIngredient<I> ingredient) {
		if (ingredient.getType() != VanillaTypes.ITEM_STACK) {
			return false;
		}

		return ingredient.getItemStack().map(stack -> {
			Optional<Slot> target = gui.getMenu().getOpenContainer().flatMap(container -> container.getSlots().stream()
					.filter(slot -> slot instanceof IFilterSlot && slot.isActive() && slot.getItem().isEmpty() && slot.mayPlace(stack)).findFirst());
			target.ifPresent(slot -> ClientPacketDistributor.sendToServer(new SetGhostSlotPayload(stack, slot.index)));
			return target.isPresent();
		}).orElse(false);
	}
}
