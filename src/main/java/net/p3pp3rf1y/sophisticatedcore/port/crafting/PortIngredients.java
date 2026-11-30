package net.p3pp3rf1y.sophisticatedcore.port.crafting;

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Static replacements for the NeoForge ingredient classes (DataComponentIngredient, CompoundIngredient) that this mod builds in code. */
public final class PortIngredients {
	private PortIngredients() {
	}

	/**
	 * NeoForge DataComponentIngredient#of(strict, stack), mapped to fabric:components. Fabric's ingredient matches stacks that have the
	 * components of the given stack (the NeoForge non strict mode); there is no exact match mode, which only matters for matching and not
	 * for how the recipe viewers display the ingredient.
	 */
	public static Ingredient dataComponent(boolean strict, ItemStack stack) {
		return DefaultCustomIngredients.components(stack);
	}

	/** NeoForge CompoundIngredient#of, mapped to fabric:any. */
	public static Ingredient compound(Ingredient... ingredients) {
		return DefaultCustomIngredients.any(ingredients);
	}
}
