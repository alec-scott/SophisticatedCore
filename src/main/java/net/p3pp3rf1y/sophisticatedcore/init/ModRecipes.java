package net.p3pp3rf1y.sophisticatedcore.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;
import net.p3pp3rf1y.sophisticatedcore.crafting.EnderLinkerClearRecipe;
import net.p3pp3rf1y.sophisticatedcore.crafting.EnderLinkerEndpointRecipe;
import net.p3pp3rf1y.sophisticatedcore.crafting.ItemEnabledCondition;
import net.p3pp3rf1y.sophisticatedcore.crafting.UpgradeClearRecipe;
import net.p3pp3rf1y.sophisticatedcore.crafting.UpgradeNextTierRecipe;

import java.util.function.Supplier;

public class ModRecipes {
	private ModRecipes() {
	}

	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER,
			SophisticatedCore.MOD_ID);

	public static final Supplier<RecipeSerializer<UpgradeNextTierRecipe>> UPGRADE_NEXT_TIER_SERIALIZER = RECIPE_SERIALIZERS.register("upgrade_next_tier",
			() -> UpgradeNextTierRecipe.SERIALIZER);
	public static final Supplier<RecipeSerializer<UpgradeClearRecipe>> UPGRADE_CLEAR_SERIALIZER = RECIPE_SERIALIZERS.register("upgrade_clear",
			() -> UpgradeClearRecipe.SERIALIZER);
	public static final Supplier<RecipeSerializer<EnderLinkerEndpointRecipe>> ENDER_LINKER_ENDPOINT_SERIALIZER = RECIPE_SERIALIZERS
			.register("ender_linker_endpoint", () -> EnderLinkerEndpointRecipe.SERIALIZER);
	public static final Supplier<RecipeSerializer<EnderLinkerClearRecipe>> ENDER_LINKER_CLEAR_SERIALIZER = RECIPE_SERIALIZERS.register("ender_linker_clear",
			() -> EnderLinkerClearRecipe.SERIALIZER);

	public static void register() {
		ResourceConditions.register(ItemEnabledCondition.TYPE);
		// Fabric only sends recipes of opted-in serializers to clients, and indexes them when the recipe map is built, so the opt-in happens at init
		// (RecipeHelper#markRecipesForSync on server start is too late for the first recipe load)
		net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(UpgradeNextTierRecipe.SERIALIZER);
		net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(UpgradeClearRecipe.SERIALIZER);
		net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(EnderLinkerEndpointRecipe.SERIALIZER);
		net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(EnderLinkerClearRecipe.SERIALIZER);
	}
}
