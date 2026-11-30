package net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.rei;

import net.p3pp3rf1y.sophisticatedcore.compat.ICompat;
import net.p3pp3rf1y.sophisticatedcore.compat.recipeviewers.common.CommonPayloads;
import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;

public class ReiCompat implements ICompat {
	@Override
	public void init() {
		registerPackets();
	}

	@Override
	public void setup() {
		// noop
	}

	private void registerPackets() {
		PayloadRegistrar.playToServer(ReiTransferRecipePayload.TYPE, ReiTransferRecipePayload.STREAM_CODEC, ReiTransferRecipePayload::handlePayload);

		CommonPayloads.registerPackets();
	}
}
