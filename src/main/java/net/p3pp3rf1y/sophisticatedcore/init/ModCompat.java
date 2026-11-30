package net.p3pp3rf1y.sophisticatedcore.init;

import net.p3pp3rf1y.sophisticatedcore.compat.CompatInfo;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatModIds;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry;
import net.p3pp3rf1y.sophisticatedcore.compat.create.CreateCompat;
import net.p3pp3rf1y.sophisticatedcore.compat.trinkets.TrinketsCompat;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.jei.JeiCompat;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.rei.ReiCompat;

public class ModCompat {
	private ModCompat() {
	}

	public static void register() {
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.JEI), () -> () -> new JeiCompat());
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.REI), () -> () -> new ReiCompat());
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.TRINKETS), () -> () -> new TrinketsCompat());
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.CREATE), () -> () -> new CreateCompat());
		// TODO reenable when emi updates, also uncomment in Chipped and Sawmill compats, also reenable in all other mods
		// CompatRegistry.registerCompat(new CompatInfo(CompatModIds.EMI), () -> modBus -> new EmiCompat());
		// Disabled during 26.1 port until upstream API stabilizes.
		// CompatRegistry.registerCompat(new CompatInfo(CompatModIds.ACCESSORIES), () -> mobBus -> new AccessoriesCompat());
		// CompatRegistry.registerCompat(new CompatInfo(CompatModIds.QUARK, null), QuarkCompat::new); //TODO readd quark compat
	}
}
