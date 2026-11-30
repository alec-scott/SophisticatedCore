package net.p3pp3rf1y.sophisticatedcore.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.port.event.PortEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge fires PlayerEvent.ItemCraftedEvent at the end of ResultSlot#checkTakeAchievements. */
@Mixin(ResultSlot.class)
public abstract class MixinResultSlot {
	@Shadow
	@org.spongepowered.asm.mixin.Final
	private Player player;

	@Shadow
	@org.spongepowered.asm.mixin.Final
	private CraftingContainer craftSlots;

	@Inject(method = "checkTakeAchievements", at = @At("TAIL"))
	private void sophisticatedcore$fireItemCrafted(ItemStack stack, CallbackInfo ci) {
		PortEvents.ITEM_CRAFTED.invoker().onCrafted(player, stack, craftSlots);
	}
}
