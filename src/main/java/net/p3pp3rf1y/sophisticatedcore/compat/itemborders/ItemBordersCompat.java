package net.p3pp3rf1y.sophisticatedcore.compat.itemborders;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;

public class ItemBordersCompat implements ICompat {
	@Override
	public void setup() {
		if ((FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)) {
			ItemBordersCompatClient.registerBorderDecorationRenderer();
		}
	}
}
