package net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.CoreRecipeViewerDisplays;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.IRecipeViewerDisplayCatalog;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.RecipeViewerDisplayCatalog;

/** Registered through the rei_client entrypoint (NeoForge used @REIPluginClient). */
@SuppressWarnings("unused")
public class CoreReiClientPlugin implements REIClientPlugin {
	private IRecipeViewerDisplayCatalog catalog = null;

	private IRecipeViewerDisplayCatalog getCatalog() {
		if (catalog == null) {
			catalog = new RecipeViewerDisplayCatalog();
			CoreRecipeViewerDisplays.register(catalog);
		}
		return catalog;
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		// the upstream REI compat was never finished (its registration was commented out): the display generators of the catalog are registered
		// for every focused stack, like the JEI recipe manager plugins do
		registry.registerGlobalDisplayGenerator(new CraftingSpecReiDisplayGenerator(this::getCatalog, stack -> true));
		registry.registerGlobalDisplayGenerator(new SmithingSpecReiDisplayGenerator(this::getCatalog, stack -> true));
		registry.registerGlobalDisplayGenerator(new GroupedCraftingReiDisplayGenerator(this::getCatalog, stack -> true));
	}
}
